package tn.sahti.backend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import tn.sahti.backend.dto.MealAiEstimateDto;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Base64;
import java.util.List;
import java.util.Map;

@Service
public class MealImageAnalysisService {
    private static final double DEFAULT_PORTION_GRAMS = 300.0;

    // Used only for the Gemini HTTP payload; keep it independent from Spring's MVC JSON mapper.
    private final ObjectMapper mapper = new ObjectMapper();
    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15)).build();

    @Value("${sahti.ai.gemini.api-key:}")
    private String apiKey;

    @Value("${sahti.ai.gemini.model:gemini-3.8-flash}")
    private String model;

    public MealAiEstimateDto estimate(MultipartFile image) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "L'analyse IA n'est pas configurée. Définissez GEMINI_API_KEY sur le backend.");
        }
        if (image == null || image.isEmpty() || image.getSize() > 5 * 1024 * 1024) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choisissez une image de repas de 5 Mo maximum.");
        }
        String mime = image.getContentType();
        if (mime == null || !List.of("image/jpeg", "image/png", "image/webp").contains(mime)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Format accepté : JPG, PNG ou WEBP.");
        }

        try {
            String prompt = "Analyse cette photo de repas. Identifie le plat et ses principaux composants. "
                    + "Estime les calories nutritionnelles par 100 g pour le plat visible, puis les calories "
                    + "pour une portion visuelle initiale de 300 g. Ne prétends pas mesurer le poids réel. "
                    + "Réponds uniquement en JSON avec name (nom concis en français), caloriesPer100g "
                    + "(nombre de kcal/100g entre 20 et 900), confidence (nombre entre 0 et 1), et note "
                    + "(courte mention des incertitudes). Si ce n'est pas un aliment, indique name=\"Repas non reconnu\".";
            Map<String, Object> body = Map.of(
                    "contents", List.of(Map.of("parts", List.of(
                            Map.of("text", prompt),
                            Map.of("inline_data", Map.of("mime_type", mime,
                                    "data", Base64.getEncoder().encodeToString(image.getBytes())))
                    ))),
                    "generationConfig", Map.of("responseMimeType", "application/json", "temperature", 0.2)
            );
            String payload = mapper.writeValueAsString(body);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://generativelanguage.googleapis.com/v1beta/models/" + model + ":generateContent"))
                    .timeout(Duration.ofSeconds(60))
                    .header("Content-Type", "application/json")
                    .header("x-goog-api-key", apiKey)
                    .POST(HttpRequest.BodyPublishers.ofString(payload)).build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                        "Le service d'analyse IA n'a pas répondu. Réessayez dans quelques instants.");
            }
            JsonNode root = mapper.readTree(response.body());
            String answer = "";
            for (JsonNode part : root.path("candidates").path(0).path("content").path("parts")) {
                if (!part.path("thought").asBoolean(false) && part.hasNonNull("text")) {
                    answer = part.path("text").asText();
                }
            }
            answer = answer.replaceAll("(?s)^```(?:json)?\\s*|\\s*```$", "").trim();
            JsonNode estimate = mapper.readTree(answer);
            String name = estimate.path("name").asText("Repas reconnu").trim();
            double per100 = estimate.path("caloriesPer100g").asDouble(0);
            double confidence = estimate.path("confidence").asDouble(0.5);
            String note = estimate.path("note").asText("Estimation visuelle à confirmer.");
            if (name.isBlank() || per100 < 20 || per100 > 900) {
                throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,
                        "Le plat n'a pas pu être estimé. Reprenez une photo nette du repas.");
            }
            int calories = (int) Math.round(per100 * DEFAULT_PORTION_GRAMS / 100.0);
            return new MealAiEstimateDto(name, DEFAULT_PORTION_GRAMS, per100, calories,
                    Math.max(0, Math.min(1, confidence)), note);
        } catch (ResponseStatusException e) {
            throw e;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Analyse interrompue. Réessayez.");
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "Impossible d'analyser cette photo. Vérifiez la connexion et réessayez.");
        }
    }
}
