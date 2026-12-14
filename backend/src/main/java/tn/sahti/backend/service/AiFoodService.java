package tn.sahti.backend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import tn.sahti.backend.dto.AiAnalysisDto;
import tn.sahti.backend.entity.AiAnalysis;
import tn.sahti.backend.entity.Food;
import tn.sahti.backend.entity.User;
import tn.sahti.backend.exception.ApiException;
import tn.sahti.backend.repository.AiAnalysisRepository;
import tn.sahti.backend.repository.FoodRepository;
import tn.sahti.backend.repository.UserRepository;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;

/**
 * BF11 : analyse d'une photo de plat. Réservé aux abonnés Premium.
 * L'IA ne peut choisir QUE des ingrédients de la base SAHTI : les calories restent donc
 * calculées avec les mêmes valeurs que la saisie manuelle, et l'utilisateur peut tout corriger (BF12).
 */
@Service
@RequiredArgsConstructor
public class AiFoodService {

    private static final Set<String> TYPES_IMAGE = Set.of("image/jpeg", "image/png", "image/webp");
    private static final Set<String> CATEGORIES_EXCLUES = Set.of("plat", "entrée", "entree");

    private static final String SYSTEME = """
            Tu es l'assistant nutritionnel de SAHTI, une application tunisienne. On te montre la photo d'un plat.
            Décompose-le en ingrédients visibles et estime la quantité de chacun en grammes (poids du plat servi).
            Tu dois choisir UNIQUEMENT des ingrédients de la liste fournie, en renvoyant leur identifiant.
            Si un ingrédient visible n'est pas dans la liste, ajoute son nom dans "unrecognized".
            Réponds uniquement par un objet JSON, sans texte autour, de la forme :
            {"dishName":"nom du plat","items":[{"foodId":1,"quantityGrams":150,"confidence":0.8}],"unrecognized":["..."]}
            "confidence" est un nombre entre 0 et 1. Si l'image n'est pas un plat, renvoie "items": [].
            """;

    private final UserRepository userRepository;
    private final FoodRepository foodRepository;
    private final AiAnalysisRepository analysisRepository;
    private final PremiumService premiumService;
    private final AiClient aiClient;
    private final ObjectMapper mapper = new ObjectMapper();

    @Value("${sahti.ai.daily-limit:20}")
    private int limiteJournaliere;

    @Transactional
    public AiAnalysisDto analyser(Authentication authentication, MultipartFile image) {
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Compte introuvable"));

        premiumService.exigerPremium(user);
        verifierImage(image);

        long aujourdhui = analysisRepository.countByUserIdAndCreatedAtAfter(
                user.getId(), JournalRules.aujourdhui().atStartOfDay());
        if (aujourdhui >= limiteJournaliere) {
            throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, "AI_LIMIT_REACHED",
                    "Limite journalière d'analyses atteinte (" + limiteJournaliere + "). Revenez demain.");
        }

        List<Food> aliments = foodRepository.findAll();
        Map<Long, Food> parId = new HashMap<>();
        aliments.forEach(f -> parId.put(f.getId(), f));

        byte[] octets;
        try {
            octets = image.getBytes();
        } catch (IOException e) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "IMAGE_UNREADABLE", "Image illisible.");
        }

        String mode;
        String plat;
        List<AiAnalysisDto.Item> items = new ArrayList<>();
        List<String> nonReconnus = new ArrayList<>();

        if (aiClient.estConfigure()) {
            mode = "IA";
            JsonNode json = aiClient.lireJson(aiClient.completer(SYSTEME, contenuAvecImage(image, octets, aliments), 1200));
            plat = json.path("dishName").asText("Plat");
            for (JsonNode n : json.path("items")) {
                Food food = parId.get(n.path("foodId").asLong(-1));
                double grammes = n.path("quantityGrams").asDouble(0);
                if (food == null || grammes < 1) {
                    continue;
                }
                items.add(item(food, grammes, n.path("confidence").asDouble(0.5)));
            }
            json.path("unrecognized").forEach(n -> nonReconnus.add(n.asText()));
        } else {
            mode = "DEMO";
            Object[] demo = demo(octets, aliments);
            plat = (String) demo[0];
            @SuppressWarnings("unchecked")
            List<AiAnalysisDto.Item> liste = (List<AiAnalysisDto.Item>) demo[1];
            items.addAll(liste);
        }

        BigDecimal total = items.stream().map(AiAnalysisDto.Item::calories)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        double confiance = items.stream().mapToDouble(AiAnalysisDto.Item::confidence)
                .average().orElse(0);

        AiAnalysis sauvegarde = analysisRepository.save(AiAnalysis.builder()
                .user(user)
                .dishName(plat)
                .itemsJson(ecrire(items))
                .totalCalories(total)
                .confidence(confiance)
                .mode(mode)
                .build());

        String avertissement = "Estimation générée automatiquement — ce n'est pas un diagnostic. "
                + "Vérifiez et corrigez les ingrédients et les quantités avant d'enregistrer."
                + ("DEMO".equals(mode) ? " (Mode démonstration : aucun service d'IA n'est configuré, résultat fictif.)" : "");

        return new AiAnalysisDto(sauvegarde.getId(), mode, plat, items, total, confiance, nonReconnus, avertissement);
    }

    // ------------------------------------------------------------------

    private void verifierImage(MultipartFile image) {
        if (image == null || image.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "IMAGE_REQUIRED", "Ajoutez une photo de votre plat.");
        }
        String type = image.getContentType() == null ? "" : image.getContentType().toLowerCase(Locale.ROOT);
        if (!TYPES_IMAGE.contains(type)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "IMAGE_TYPE", "Format accepté : JPEG, PNG ou WebP.");
        }
    }

    private List<Map<String, Object>> contenuAvecImage(MultipartFile image, byte[] octets, List<Food> aliments) {
        StringBuilder liste = new StringBuilder("Ingrédients autorisés (id: nom) :\n");
        for (Food f : aliments) {
            if (!CATEGORIES_EXCLUES.contains(f.getCategory().toLowerCase(Locale.ROOT))) {
                liste.append(f.getId()).append(": ").append(f.getName()).append('\n');
            }
        }
        Map<String, Object> source = Map.of(
                "type", "base64",
                "media_type", image.getContentType().toLowerCase(Locale.ROOT),
                "data", Base64.getEncoder().encodeToString(octets));
        return List.of(
                Map.of("type", "image", "source", source),
                Map.of("type", "text", "text", liste.toString()));
    }

    private AiAnalysisDto.Item item(Food food, double grammes, double confiance) {
        BigDecimal g = BigDecimal.valueOf(Math.min(grammes, 5000)).setScale(0, RoundingMode.HALF_UP);
        BigDecimal calories = food.getCaloriesPer100g().multiply(g)
                .divide(BigDecimal.valueOf(100), 1, RoundingMode.HALF_UP);
        return new AiAnalysisDto.Item(food.getId(), food.getName(), g, calories,
                Math.max(0, Math.min(1, confiance)));
    }

    /** Résultat fictif et déterministe (selon l'image) utilisé quand aucune clé d'IA n'est configurée. */
    private Object[] demo(byte[] octets, List<Food> aliments) {
        Map<String, Food> parNom = new HashMap<>();
        aliments.forEach(f -> parNom.put(f.getName(), f));

        String[][][] plats = {
                {{"Couscous au poulet"}, {"Semoule cuite", "200"}, {"Poulet grillé", "100"},
                        {"Pois chiches cuits", "50"}, {"Carotte", "60"}, {"Huile d'olive", "10"}},
                {{"Pâtes à la sauce tomate"}, {"Pâtes cuites", "220"}, {"Sauce tomate", "100"},
                        {"Huile d'olive", "10"}, {"Ail", "5"}},
                {{"Salade tunisienne au thon"}, {"Tomate", "100"}, {"Concombre", "60"}, {"Oignon", "20"},
                        {"Thon en conserve", "50"}, {"Œuf", "50"}, {"Olives", "15"}, {"Huile d'olive", "8"}}
        };
        String[][] choisi = plats[Math.floorMod(Arrays.hashCode(octets), plats.length)];
        List<AiAnalysisDto.Item> items = new ArrayList<>();
        for (int i = 1; i < choisi.length; i++) {
            Food f = parNom.get(choisi[i][0]);
            if (f != null) {
                items.add(item(f, Double.parseDouble(choisi[i][1]), 0.6));
            }
        }
        return new Object[]{choisi[0][0], items};
    }

    private String ecrire(Object o) {
        try {
            return mapper.writeValueAsString(o);
        } catch (Exception e) {
            return "[]";
        }
    }
}
