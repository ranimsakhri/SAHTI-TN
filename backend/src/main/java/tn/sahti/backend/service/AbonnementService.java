
package tn.sahti.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import tn.sahti.backend.dto.*;
import tn.sahti.backend.entity.*;
import tn.sahti.backend.repository.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AbonnementService {

    private final AbonnementRepository abonnementRepository;
    private final PaiementRepository paiementRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    // Tarifs Premium
    private static final BigDecimal PRIX_MENSUEL =
            new BigDecimal("29.00");

    private static final BigDecimal PRIX_ANNUEL =
            new BigDecimal("290.00");

    private static final BigDecimal PRIX_COMBINE_MENSUEL =
            new BigDecimal("55.00");

    private static final BigDecimal PRIX_COMBINE_ANNUEL =
            new BigDecimal("550.00");
    // 1. Souscrire à Premium avec paiement simulé
    @Transactional
    public SouscriptionResponse souscrire(
            Authentication authentication,
            SouscriptionRequest request) {

        User user = recupererClient(authentication);

        PlanAbonnement plan;
        try {
            plan = PlanAbonnement.valueOf(request.getPlan());
        } catch (Exception e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Plan d'abonnement invalide"
            );
        }

        String typeRecu = request.getTypeAccompagnement();

        String type = typeRecu == null
                ? ""
                : typeRecu.trim().toUpperCase(java.util.Locale.ROOT);

        if (!"COACH".equals(type)
                &&!"NUTRITIONNISTE".equals(type)
                && !"NUTRITIONNISTE_ET_COACH".equals(type)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Type d'accompagnement invalide"
            );
        }

        // Vérifier si le client possède déjà un abonnement actif
        if (abonnementRepository.existsByUser_IdAndStatut(
                user.getId(), StatutAbonnement.ACTIF)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Vous possédez déjà un abonnement actif"
            );
        }

        LocalDate aujourdHui = LocalDate.now();

        BigDecimal montant;

        if ("NUTRITIONNISTE_ET_COACH".equals(type)) {

            montant = plan == PlanAbonnement.MENSUEL
                    ? PRIX_COMBINE_MENSUEL
                    : PRIX_COMBINE_ANNUEL;

        } else {

            montant = plan == PlanAbonnement.MENSUEL
                    ? PRIX_MENSUEL
                    : PRIX_ANNUEL;
        }

        LocalDate dateFin = plan == PlanAbonnement.MENSUEL
                ? aujourdHui.plusMonths(1)
                : aujourdHui.plusYears(1);

        boolean echec = Boolean.TRUE.equals(
                request.getSimulerEchec()
        );

        // Créer l'abonnement
        Abonnement abonnement = Abonnement.builder()
                .user(user)
                .plan(plan)
                .statut(echec
                        ? StatutAbonnement.EXPIRE
                        : StatutAbonnement.ACTIF)
                .typeAccompagnement(type)
                .montant(montant)
                .devise("TND")
                .dateDebut(aujourdHui)
                .dateFin(echec ? aujourdHui : dateFin)
                .renouvellementAuto(!echec)
                .build();

        abonnement = abonnementRepository.save(abonnement);

        // Enregistrer la tentative de paiement
        Paiement paiement = Paiement.builder()
                .abonnement(abonnement)
                .montant(montant)
                .devise("TND")
                .statut(echec
                        ? StatutPaiement.ECHOUE
                        : StatutPaiement.REUSSI)
                .methode("CARTE_SIMULEE")
                .build();

        paiement = paiementRepository.save(paiement);

        if (!echec) {
            notificationService.notifier(user, "ABONNEMENT", "Abonnement Premium activé",
                    "Votre abonnement est actif jusqu'au " + dateFin + ".");
        }

        return SouscriptionResponse.builder()
                .abonnement(convertirAbonnement(abonnement))
                .paiement(convertirPaiement(paiement))
                .message(echec
                        ? "Paiement refusé. Votre abonnement Premium n'a pas été activé."
                        : "Paiement accepté ! Votre abonnement Premium est maintenant actif.")
                .build();
    }


    // 2. Consulter mon abonnement
    @Transactional
    public AbonnementResponse monAbonnement(
            Authentication authentication) {

        User user = recupererClient(authentication);

        List<Abonnement> abonnements =
                abonnementRepository.findByUser_IdOrderByDateDebutDesc(
                        user.getId()
                );

        if (abonnements.isEmpty()) {
            return AbonnementResponse.builder()
                    .statut("AUCUN")
                    .devise("TND")
                    .renouvellementAuto(false)
                    .build();
        }

        Abonnement abonnement = abonnements.get(0);

        // Vérifier l'expiration
        if (abonnement.getStatut() == StatutAbonnement.ACTIF
                && abonnement.getDateFin().isBefore(LocalDate.now())) {

            abonnement.setStatut(StatutAbonnement.EXPIRE);
            abonnement.setRenouvellementAuto(false);

            abonnement = abonnementRepository.save(abonnement);
        }

        return convertirAbonnement(abonnement);
    }


    // 3. Annuler le renouvellement automatique
    @Transactional
    public AbonnementResponse annuler(
            Authentication authentication) {

        User user = recupererClient(authentication);

        Abonnement abonnement = abonnementRepository
                .findFirstByUser_IdAndStatutOrderByDateFinDesc(
                        user.getId(),
                        StatutAbonnement.ACTIF
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Aucun abonnement actif trouvé"
                ));

        // L'accès Premium reste valable jusqu'à la date de fin
        abonnement.setRenouvellementAuto(false);

        abonnement = abonnementRepository.save(abonnement);

        return convertirAbonnement(abonnement);
    }


    // 4. Historique des paiements
    @Transactional(readOnly = true)
    public List<PaiementResponse> paiements(
            Authentication authentication) {

        User user = recupererClient(authentication);

        return paiementRepository
                .findByAbonnement_User_IdOrderByDatePaiementDesc(
                        user.getId()
                )
                .stream()
                .map(this::convertirPaiement)
                .toList();
    }


    // Retrouver le client connecté
    private User recupererClient(Authentication authentication) {

        User user = userRepository.findByEmail(
                authentication.getName()
        ).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Utilisateur introuvable"
        ));

        if (user.getRole() != Role.CLIENT) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Cette fonctionnalité est réservée aux clients"
            );
        }

        return user;
    }


    // Conversion vers DTO abonnement
    private AbonnementResponse convertirAbonnement(
            Abonnement abonnement) {

        return AbonnementResponse.builder()
                .id(abonnement.getId())
                .plan(abonnement.getPlan().name())
                .statut(abonnement.getStatut().name())
                .typeAccompagnement(abonnement.getTypeAccompagnement())
                .montant(abonnement.getMontant())
                .devise(abonnement.getDevise())
                .dateDebut(abonnement.getDateDebut())
                .dateFin(abonnement.getDateFin())
                .renouvellementAuto(abonnement.getRenouvellementAuto())
                .build();
    }


    // Conversion vers DTO paiement
    private PaiementResponse convertirPaiement(Paiement paiement) {

        return PaiementResponse.builder()
                .id(paiement.getId())
                .montant(paiement.getMontant())
                .devise(paiement.getDevise())
                .statut(paiement.getStatut().name())
                .methode(paiement.getMethode())
                .reference(paiement.getReference())
                .plan(paiement.getAbonnement().getPlan().name())
                .datePaiement(paiement.getDatePaiement())
                .build();
    }
}
