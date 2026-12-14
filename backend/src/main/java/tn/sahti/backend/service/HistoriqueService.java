package tn.sahti.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.sahti.backend.dto.HistoriqueDto;
import tn.sahti.backend.entity.Activite;
import tn.sahti.backend.entity.MealLog;
import tn.sahti.backend.entity.MealLogItem;
import tn.sahti.backend.entity.Profil;
import tn.sahti.backend.entity.Role;
import tn.sahti.backend.entity.User;
import tn.sahti.backend.exception.ApiException;
import tn.sahti.backend.repository.ActiviteRepository;
import tn.sahti.backend.repository.MealLogRepository;
import tn.sahti.backend.repository.ProfilRepository;
import tn.sahti.backend.repository.UserRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Historique avancé et progression : agrégation jour par jour des repas (calories consommées)
 * et des activités (calories dépensées, minutes) sur une période.
 */
@Service
@RequiredArgsConstructor
public class HistoriqueService {

    public static final int JOURS_MAX = 365;

    private final MealLogRepository mealLogRepository;
    private final ActiviteRepository activiteRepository;
    private final ProfilRepository profilRepository;
    private final UserRepository userRepository;
    private final DemandeService demandeService;
    private final AccesService acces;

    /** Historique du client connecté (Premium). */
    @Transactional(readOnly = true)
    public HistoriqueDto monHistorique(Authentication authentication, int jours) {
        User client = acces.clientPremium(authentication);
        return construire(client, jours);
    }

    /** Suivi d'un client par son professionnel : uniquement si la demande a été acceptée. */
    @Transactional(readOnly = true)
    public HistoriqueDto historiqueDuClient(Authentication authentication, Long clientId, int jours) {
        User pro = acces.professionnel(authentication);
        demandeService.exigerClientSuivi(pro, clientId);
        User client = userRepository.findById(clientId)
                .filter(u -> u.getRole() == Role.CLIENT)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "CLIENT_NOT_FOUND", "Client introuvable."));
        return construire(client, jours);
    }

    private HistoriqueDto construire(User client, int joursDemandes) {
        int nbJours = Math.max(1, Math.min(joursDemandes, JOURS_MAX));
        LocalDate fin = JournalRules.aujourdhui();
        LocalDate debut = fin.minusDays(nbJours - 1L);

        Map<LocalDate, Double> consommees = new HashMap<>();
        Map<LocalDate, Integer> nbRepas = new HashMap<>();
        for (MealLog meal : mealLogRepository.findAllByUserIdAndDateBetweenOrderByDateAscIdAsc(
                client.getId(), debut, fin)) {
            double total = meal.getItems().stream()
                    .map(MealLogItem::getCalories)
                    .mapToDouble(java.math.BigDecimal::doubleValue)
                    .sum();
            consommees.merge(meal.getDate(), total, Double::sum);
            nbRepas.merge(meal.getDate(), 1, Integer::sum);
        }

        Map<LocalDate, Integer> depensees = new HashMap<>();
        Map<LocalDate, Integer> minutes = new HashMap<>();
        Map<LocalDate, Integer> nbActivites = new HashMap<>();
        for (Activite a : activiteRepository
                .findAllByUser_IdAndDateEnregistrementBetweenOrderByDateEnregistrementAscIdAsc(
                        client.getId(), debut, fin)) {
            depensees.merge(a.getDateEnregistrement(), a.getCaloriesDepensees(), Integer::sum);
            minutes.merge(a.getDateEnregistrement(), a.getDuree(), Integer::sum);
            nbActivites.merge(a.getDateEnregistrement(), 1, Integer::sum);
        }

        List<HistoriqueDto.Jour> jours = new ArrayList<>();
        double totalConsommees = 0;
        double totalDepensees = 0;
        double totalBilan = 0;
        int joursAvecRepas = 0;
        int joursAvecActivite = 0;
        int joursAvecDonnees = 0;
        int totalRepas = 0;
        int totalActivites = 0;
        int totalMinutes = 0;

        for (LocalDate d = debut; !d.isAfter(fin); d = d.plusDays(1)) {
            double cons = arrondi(consommees.getOrDefault(d, 0.0));
            int dep = depensees.getOrDefault(d, 0);
            int repas = nbRepas.getOrDefault(d, 0);
            int activites = nbActivites.getOrDefault(d, 0);
            int min = minutes.getOrDefault(d, 0);

            jours.add(new HistoriqueDto.Jour(d, cons, dep, arrondi(cons - dep), repas, activites, min));

            totalConsommees += cons;
            totalDepensees += dep;
            totalRepas += repas;
            totalActivites += activites;
            totalMinutes += min;
            if (repas > 0) {
                joursAvecRepas++;
            }
            if (activites > 0) {
                joursAvecActivite++;
            }
            if (repas > 0 || activites > 0) {
                joursAvecDonnees++;
                totalBilan += cons - dep;
            }
        }

        Profil profil = profilRepository.findByUser(client).orElse(null);

        return new HistoriqueDto(
                debut,
                fin,
                nbJours,
                joursAvecDonnees,
                moyenne(totalConsommees, joursAvecRepas),
                moyenne(totalDepensees, joursAvecActivite),
                moyenne(totalBilan, joursAvecDonnees),
                totalRepas,
                totalActivites,
                totalMinutes,
                arrondi(totalDepensees),
                profil == null ? null : profil.getPoids(),
                profil == null ? null : profil.getObjectif(),
                jours
        );
    }

    private static double moyenne(double total, int nb) {
        return nb == 0 ? 0 : arrondi(total / nb);
    }

    private static double arrondi(double valeur) {
        return Math.round(valeur * 10.0) / 10.0;
    }
}
