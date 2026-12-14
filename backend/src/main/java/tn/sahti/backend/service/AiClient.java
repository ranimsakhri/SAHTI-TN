package tn.sahti.backend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import tn.sahti.backend.exception.ApiException;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class AiClient {

    private static final Logger log =
            LoggerFactory.getLogger(AiClient.class);

    private static final String URL =
            "https://generativelanguage.googleapis.com/v1beta/models/";

    private final ObjectMapper mapper = new ObjectMapper();

    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .build();

    @Value("${sahti.ai.api-key:}")
    private String apiKey;

    @Value("${sahti.ai.model:gemini-3.8-flash}")
    private String model;

    // Modèle de secours utilisé si le modèle principal reste surchargé (503). Vide = pas de secours.
    @Value("${sahti.ai.fallback-model:gemini-3.5-flash-lite}")
    private String fallbackModel;

    private static final int TENTATIVES_PAR_MODELE = 3;

    public boolean estConfigure() {
        return apiKey != null && !apiKey.isBlank();
    }

    public String completer(
            String systeme,
            List<Map<String, Object>> contenu,
            int maxTokens
    ) {
        try {
            // Convertir le contenu image/texte vers le format Gemini
            List<Map<String, Object>> parts = new ArrayList<>();

            for (Map<String, Object> bloc : contenu) {

                String type = (String) bloc.get("type");

                if ("text".equals(type)) {

                    parts.add(Map.of(
                            "text",
                            bloc.get("text")
                    ));

                } else if ("image".equals(type)) {

                    Map<String, Object> source =
                            (Map<String, Object>) bloc.get("source");

                    parts.add(Map.of(
                            "inlineData",
                            Map.of(
                                    "mimeType", source.get("media_type"),
                                    "data", source.get("data")
                            )
                    ));
                }
            }

            // Instruction système
            Map<String, Object> systemInstruction = Map.of(
                    "parts",
                    List.of(Map.of("text", systeme))
            );

            // Message utilisateur
            Map<String, Object> userContent = Map.of(
                    "role", "user",
                    "parts", parts
            );

            // Configuration de génération
            Map<String, Object> generationConfig = Map.of(
                    "maxOutputTokens", maxTokens,
                    "responseMimeType", "application/json"
            );

            // Corps de la requête Gemini
            Map<String, Object> corps = Map.of(
                    "systemInstruction", systemInstruction,
                    "contents", List.of(userContent),
                    "generationConfig", generationConfig
            );

            String corpsJson = mapper.writeValueAsString(corps);

            HttpResponse<String> reponse = envoyerAvecReprises(corpsJson);

            if (reponse.statusCode() / 100 != 2) {
                throw indisponible();
            }

            // Récupérer le texte généré par Gemini
            JsonNode json = mapper.readTree(reponse.body());

            StringBuilder texte = new StringBuilder();

            for (JsonNode part : json
                    .path("candidates")
                    .path(0)
                    .path("content")
                    .path("parts")) {

                if (part.has("text")) {
                    texte.append(part.path("text").asText());
                }
            }

            if (texte.isEmpty()) {
                throw indisponible();
            }

            return texte.toString();

        } catch (ApiException e) {
            throw e;

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw indisponible();

        } catch (Exception e) {
            log.warn("Erreur lors de l'appel à Gemini", e);
            throw indisponible();
        }
    }

    /**
     * Les erreurs 429/500/503/504 de Gemini sont temporaires (« high demand ») : on réessaie avec une
     * courte attente, puis on bascule sur le modèle de secours avant d'abandonner.
     */
    private HttpResponse<String> envoyerAvecReprises(String corpsJson) throws Exception {
        List<String> modeles = new ArrayList<>();
        modeles.add(model);
        if (fallbackModel != null && !fallbackModel.isBlank() && !fallbackModel.equals(model)) {
            modeles.add(fallbackModel);
        }

        HttpResponse<String> derniere = null;
        for (String modele : modeles) {
            for (int essai = 1; essai <= TENTATIVES_PAR_MODELE; essai++) {
                HttpRequest requete = HttpRequest.newBuilder()
                        .uri(URI.create(URL + modele + ":generateContent"))
                        .timeout(Duration.ofSeconds(60))
                        .header("Content-Type", "application/json")
                        .header("x-goog-api-key", apiKey)
                        .POST(HttpRequest.BodyPublishers.ofString(corpsJson))
                        .build();

                derniere = http.send(requete, HttpResponse.BodyHandlers.ofString());
                int code = derniere.statusCode();

                if (code / 100 == 2) {
                    if (!modele.equals(model)) {
                        log.info("Gemini : réponse obtenue avec le modèle de secours {}", modele);
                    }
                    return derniere;
                }

                boolean temporaire = code == 429 || code == 500 || code == 503 || code == 504;
                log.warn("Gemini API ({}) : HTTP {} (essai {}/{}) - {}",
                        modele, code, essai, TENTATIVES_PAR_MODELE, derniere.body());
                if (!temporaire) {
                    return derniere;   // clé invalide, modèle inconnu... inutile de réessayer
                }
                if (essai < TENTATIVES_PAR_MODELE) {
                    Thread.sleep(essai * 2000L);   // 2 s puis 4 s
                }
            }
        }
        return derniere;
    }

    public JsonNode lireJson(String texte) {
        try {
            String propre = texte.trim();

            int debut = propre.indexOf('{');
            int fin = propre.lastIndexOf('}');

            if (debut < 0 || fin <= debut) {
                throw new IllegalArgumentException("JSON introuvable");
            }

            return mapper.readTree(
                    propre.substring(debut, fin + 1)
            );

        } catch (Exception e) {
            throw new ApiException(
                    HttpStatus.BAD_GATEWAY,
                    "AI_BAD_RESPONSE",
                    "La réponse du service d'IA est inexploitable. Réessayez."
            );
        }
    }

    private ApiException indisponible() {
        return new ApiException(
                HttpStatus.BAD_GATEWAY,
                "AI_UNAVAILABLE",
                "Le service d'analyse est momentanément indisponible. Réessayez plus tard."
        );
    }
}