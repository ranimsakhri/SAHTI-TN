package tn.sahti.backend.service;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tn.sahti.backend.dto.AiPlanProposalDto;
import tn.sahti.backend.entity.Profil;
import tn.sahti.backend.entity.User;
import tn.sahti.backend.exception.ApiException;
import tn.sahti.backend.repository.ProfilRepository;
import tn.sahti.backend.repository.UserRepository;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * BF26 : proposition INDICATIVE de plan nutritionnel à partir du profil et de l'objectif.
 * Les besoins caloriques sont calculés de façon déterministe (Mifflin-St Jeor) ; l'IA, si elle est
 * configurée, ne fait que proposer la composition des repas. Une validation par un nutritionniste
 * est toujours recommandée.
 */
@Service
@RequiredArgsConstructor
public class AiPlanService {

    private static final String SYSTEME = """
            Tu es l'assistant nutritionnel de SAHTI (cuisine tunisienne). Propose une journée type équilibrée
            qui respecte la cible calorique, les préférences et les allergies indiquées. Réponds uniquement
            par un objet JSON : {"repas":[{"type":"PETIT_DEJEUNER|DEJEUNER|DINER|COLLATION","description":"...","calories":123}],
            "conseils":["...","..."]}. La somme des calories doit être proche de la cible. Pas de conseils médicaux.
            """;

    private static final Map<String, Double> REPARTITION = Map.of(
            "PETIT_DEJEUNER", 0.25, "DEJEUNER", 0.35, "DINER", 0.30, "COLLATION", 0.10);

    private final UserRepository userRepository;
    private final ProfilRepository profilRepository;
    private final PremiumService premiumService;
    private final AiClient aiClient;

    @Transactional(readOnly = true)
    public AiPlanProposalDto proposer(Authentication authentication) {
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Compte introuvable"));
        premiumService.exigerPremium(user);

        Profil profil = profilRepository.findByUser(user)
                .orElseThrow(() -> new ApiException(HttpStatus.CONFLICT, "PROFILE_REQUIRED",
                        "Complétez votre profil (poids, taille, objectif) pour obtenir une proposition."));

        int cible = caloriesCibles(profil);

        List<AiPlanProposalDto.Meal> repas = null;
        List<String> conseils = null;
        String source = "REGLES";

        if (aiClient.estConfigure()) {
            try {
                String demande = "Profil : sexe=" + profil.getSexe() + ", poids=" + profil.getPoids()
                        + " kg, taille=" + profil.getTaille() + " cm, objectif=" + profil.getObjectif()
                        + ", activité=" + profil.getNiveauActivite() + ". Cible : " + cible + " kcal/jour.";
                JsonNode json = aiClient.lireJson(aiClient.completer(SYSTEME,
                        List.of(Map.of("type", "text", "text", demande)), 1200));
                List<AiPlanProposalDto.Meal> lu = new ArrayList<>();
                for (JsonNode n : json.path("repas")) {
                    lu.add(new AiPlanProposalDto.Meal(n.path("type").asText("DEJEUNER"),
                            n.path("description").asText(""), n.path("calories").asInt(0)));
                }
                List<String> c = new ArrayList<>();
                json.path("conseils").forEach(n -> c.add(n.asText()));
                if (!lu.isEmpty()) {
                    repas = lu;
                    conseils = c;
                    source = "IA";
                }
            } catch (ApiException e) {
                // Repli silencieux sur la proposition par règles
            }
        }

        if (repas == null) {
            repas = repasParRegles(cible, profil.getObjectif());
            conseils = conseils(profil.getObjectif());
        }

        return new AiPlanProposalDto(cible, source, repas, conseils, true,
                "Proposition indicative générée automatiquement, sans valeur de prescription médicale. "
                        + "Faites-la valider par un nutritionniste, surtout en cas de pathologie ou d'allergie.");
    }

    // ------------------------------------------------------------------

    int caloriesCibles(Profil p) {
        double poids = p.getPoids() == null ? 70 : p.getPoids();
        double taille = p.getTaille() == null ? 170 : p.getTaille();
        int age = p.getDateNaissance() == null ? 30
                : Period.between(p.getDateNaissance(), LocalDate.now()).getYears();
        boolean homme = p.getSexe() != null && p.getSexe().toLowerCase(Locale.ROOT).startsWith("h");

        double metabolisme = 10 * poids + 6.25 * taille - 5 * age + (homme ? 5 : -161);
        double facteur = switch (p.getNiveauActivite() == null ? "" : p.getNiveauActivite()) {
            case "SEDENTAIRE" -> 1.2;
            case "LEGER" -> 1.375;
            case "MODERE" -> 1.55;
            case "INTENSE" -> 1.725;
            case "TRES_INTENSE" -> 1.9;
            default -> 1.4;
        };
        String objectif = p.getObjectif() == null ? "" : p.getObjectif().toLowerCase(Locale.ROOT);
        int ajustement = objectif.contains("perdre") ? -400 : objectif.contains("prendre") ? 300 : 0;

        int cible = (int) Math.round(metabolisme * facteur + ajustement);
        return Math.max(homme ? 1500 : 1200, cible);
    }

    private List<AiPlanProposalDto.Meal> repasParRegles(int cible, String objectif) {
        boolean perte = objectif != null && objectif.toLowerCase(Locale.ROOT).contains("perdre");
        Map<String, String> idees = Map.of(
                "PETIT_DEJEUNER", "Pain complet, œuf, yaourt nature et quelques dattes",
                "DEJEUNER", perte
                        ? "Poulet grillé, légumes vapeur et un peu de semoule complète"
                        : "Couscous aux légumes et pois chiches, avec une portion de poulet",
                "DINER", perte
                        ? "Chorba frik légère et salade tunisienne"
                        : "Ojja aux œufs, salade méchouia et pain complet",
                "COLLATION", "Un fruit de saison et quelques amandes");
        List<AiPlanProposalDto.Meal> repas = new ArrayList<>();
        for (String type : List.of("PETIT_DEJEUNER", "DEJEUNER", "DINER", "COLLATION")) {
            repas.add(new AiPlanProposalDto.Meal(type, idees.get(type),
                    (int) Math.round(cible * REPARTITION.get(type) / 10.0) * 10));
        }
        return repas;
    }

    private List<String> conseils(String objectif) {
        List<String> conseils = new ArrayList<>(List.of(
                "Buvez 1,5 à 2 litres d'eau par jour.",
                "Privilégiez l'huile d'olive en quantité mesurée et limitez les fritures.",
                "Répartissez vos apports sur la journée et évitez de sauter des repas."));
        if (objectif != null && objectif.toLowerCase(Locale.ROOT).contains("perdre")) {
            conseils.add("Associez ce plan à 150 minutes d'activité physique modérée par semaine.");
        }
        return conseils;
    }
}
