package tn.sahti.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.sahti.backend.dto.CreateCreneauRequest;
import tn.sahti.backend.dto.CreateRendezVousRequest;
import tn.sahti.backend.dto.CreneauDto;
import tn.sahti.backend.dto.RendezVousDto;
import tn.sahti.backend.entity.Creneau;
import tn.sahti.backend.entity.DemandeStatut;
import tn.sahti.backend.entity.RendezVous;
import tn.sahti.backend.entity.RendezVousStatut;
import tn.sahti.backend.entity.User;
import tn.sahti.backend.exception.ApiException;
import tn.sahti.backend.repository.CreneauRepository;
import tn.sahti.backend.repository.DemandeRepository;
import tn.sahti.backend.repository.RendezVousRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/** BF18 : disponibilités des professionnels et rendez-vous des clients. */
@Service
@RequiredArgsConstructor
public class RendezVousService {

    private static final List<RendezVousStatut> ACTIFS = List.of(RendezVousStatut.EN_ATTENTE, RendezVousStatut.CONFIRME);
    private static final DateTimeFormatter FORMAT_NOTIF =
            DateTimeFormatter.ofPattern("EEEE d MMMM 'à' HH:mm", Locale.FRENCH);

    private final RendezVousRepository rendezVousRepository;
    private final CreneauRepository creneauRepository;
    private final DemandeRepository demandeRepository;
    private final NotificationService notificationService;
    private final AccesService acces;

    // ---------------------------------------------------------------- Client

    @Transactional
    public RendezVousDto reserver(Authentication authentication, CreateRendezVousRequest request) {
        User client = acces.clientPremium(authentication);

        // Verrou sur le créneau : deux réservations simultanées ne peuvent pas aboutir
        Creneau creneau = creneauRepository.findByIdForUpdate(request.creneauId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "CRENEAU_NOT_FOUND",
                        "Créneau introuvable."));
        User professionnel = creneau.getProfessionnel();

        if (!demandeRepository.existsByClientIdAndProfessionnelIdAndStatut(
                client.getId(), professionnel.getId(), DemandeStatut.ACCEPTEE)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "DEMANDE_NON_ACCEPTEE",
                    "Vous pouvez prendre rendez-vous une fois votre demande acceptée par ce professionnel.");
        }

        if (!Boolean.TRUE.equals(creneau.getDisponible())) {
            throw new ApiException(HttpStatus.CONFLICT, "CRENEAU_INDISPONIBLE",
                    "Ce créneau vient d'être réservé. Choisissez-en un autre.");
        }

        LocalDateTime debut = LocalDateTime.of(creneau.getDate(), creneau.getHeureDebut());
        if (!debut.isAfter(maintenant())) {
            throw new ApiException(HttpStatus.CONFLICT, "CRENEAU_PASSE", "Ce créneau est déjà passé.");
        }

        // Pas deux rendez-vous qui se chevauchent pour le même client
        boolean chevauche = rendezVousRepository
                .findActifsDuClient(client.getId(), ACTIFS, creneau.getDate()).stream()
                .map(RendezVous::getCreneau)
                .anyMatch(autre -> autre.getDate().equals(creneau.getDate())
                        && autre.getHeureDebut().isBefore(creneau.getHeureFin())
                        && autre.getHeureFin().isAfter(creneau.getHeureDebut()));
        if (chevauche) {
            throw new ApiException(HttpStatus.CONFLICT, "RDV_CHEVAUCHEMENT",
                    "Vous avez déjà un rendez-vous sur cette plage horaire.");
        }

        creneau.setDisponible(false);
        RendezVous rdv = rendezVousRepository.save(RendezVous.builder()
                .client(client)
                .professionnel(professionnel)
                .creneau(creneau)
                .motif(request.motif() == null || request.motif().isBlank() ? null : request.motif().trim())
                .statut(RendezVousStatut.CONFIRME)
                .build());

        String quand = debut.format(FORMAT_NOTIF);
        notificationService.notifier(client, "RENDEZ_VOUS", "Rendez-vous confirmé 📅",
                "Avec " + AccesService.nomComplet(professionnel) + " le " + quand + ".");
        notificationService.notifier(professionnel, "RENDEZ_VOUS", "Nouveau rendez-vous",
                AccesService.nomComplet(client) + " a réservé le " + quand + ".");

        return RendezVousDto.from(rdv);
    }

    @Transactional
    public List<RendezVousDto> mesRendezVous(Authentication authentication) {
        User client = acces.client(authentication);
        cloturerTermines();
        return rendezVousRepository.findAllByClient(client.getId()).stream().map(RendezVousDto::from).toList();
    }

    @Transactional
    public RendezVousDto annulerParClient(Authentication authentication, Long id) {
        User client = acces.client(authentication);
        RendezVous rdv = rendezVousRepository.findByIdAndClientId(id, client.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "RDV_NOT_FOUND",
                        "Rendez-vous introuvable."));
        annuler(rdv, client, rdv.getProfessionnel());
        return RendezVousDto.from(rdv);
    }

    // ---------------------------------------------------------- Professionnel

    @Transactional
    public List<RendezVousDto> rendezVousDuProfessionnel(Authentication authentication) {
        User pro = acces.professionnel(authentication);
        cloturerTermines();
        return rendezVousRepository.findAllByProfessionnel(pro.getId()).stream().map(RendezVousDto::from).toList();
    }

    @Transactional
    public RendezVousDto annulerParProfessionnel(Authentication authentication, Long id) {
        User pro = acces.professionnel(authentication);
        RendezVous rdv = rendezVousRepository.findByIdAndProfessionnelId(id, pro.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "RDV_NOT_FOUND",
                        "Rendez-vous introuvable."));
        annuler(rdv, pro, rdv.getClient());
        return RendezVousDto.from(rdv);
    }

    @Transactional(readOnly = true)
    public List<CreneauDto> mesCreneaux(Authentication authentication) {
        User pro = acces.professionnel(authentication);
        return creneauRepository
                .findAllByProfessionnelIdAndDateGreaterThanEqualOrderByDateAscHeureDebutAsc(
                        pro.getId(), JournalRules.aujourdhui())
                .stream().map(CreneauDto::from).toList();
    }

    @Transactional
    public CreneauDto ajouterCreneau(Authentication authentication, CreateCreneauRequest request) {
        User pro = acces.professionnel(authentication);

        if (!request.heureFin().isAfter(request.heureDebut())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "CRENEAU_INVALIDE",
                    "L'heure de fin doit être postérieure à l'heure de début.");
        }
        if (!LocalDateTime.of(request.date(), request.heureDebut()).isAfter(maintenant())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "CRENEAU_PASSE",
                    "Le créneau doit être dans le futur.");
        }
        boolean chevauche = creneauRepository.findAllByProfessionnelIdAndDate(pro.getId(), request.date()).stream()
                .anyMatch(c -> c.getHeureDebut().isBefore(request.heureFin())
                        && c.getHeureFin().isAfter(request.heureDebut()));
        if (chevauche) {
            throw new ApiException(HttpStatus.CONFLICT, "CRENEAU_CHEVAUCHEMENT",
                    "Ce créneau chevauche une disponibilité existante.");
        }

        return CreneauDto.from(creneauRepository.save(Creneau.builder()
                .professionnel(pro)
                .date(request.date())
                .heureDebut(request.heureDebut())
                .heureFin(request.heureFin())
                .disponible(true)
                .build()));
    }

    @Transactional
    public void supprimerCreneau(Authentication authentication, Long id) {
        User pro = acces.professionnel(authentication);
        Creneau creneau = creneauRepository.findByIdAndProfessionnelId(id, pro.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "CRENEAU_NOT_FOUND",
                        "Créneau introuvable."));
        if (!Boolean.TRUE.equals(creneau.getDisponible())) {
            throw new ApiException(HttpStatus.CONFLICT, "CRENEAU_RESERVE",
                    "Ce créneau est réservé : annulez d'abord le rendez-vous.");
        }
        creneauRepository.delete(creneau);
    }

    // -------------------------------------------------- Tâches automatiques

    /** Passe à TERMINE les rendez-vous confirmés dont l'heure de fin est dépassée. */
    @Transactional
    public int cloturerTermines() {
        LocalDateTime maintenant = maintenant();
        int nb = 0;
        for (RendezVous rdv : rendezVousRepository.findByStatutEntre(
                RendezVousStatut.CONFIRME, LocalDate.of(2000, 1, 1), maintenant.toLocalDate())) {
            Creneau c = rdv.getCreneau();
            if (!LocalDateTime.of(c.getDate(), c.getHeureFin()).isAfter(maintenant)) {
                rdv.setStatut(RendezVousStatut.TERMINE);
                nb++;
            }
        }
        return nb;
    }

    /** Envoie un rappel (client et professionnel) pour les rendez-vous des 24 prochaines heures. */
    @Transactional
    public int envoyerRappels() {
        LocalDateTime maintenant = maintenant();
        int nb = 0;
        for (RendezVous rdv : rendezVousRepository.findByStatutEntre(
                RendezVousStatut.CONFIRME, maintenant.toLocalDate(), maintenant.toLocalDate().plusDays(1))) {
            if (Boolean.TRUE.equals(rdv.getRappelEnvoye())) {
                continue;
            }
            Creneau c = rdv.getCreneau();
            LocalDateTime debut = LocalDateTime.of(c.getDate(), c.getHeureDebut());
            if (debut.isAfter(maintenant) && debut.isBefore(maintenant.plusHours(24))) {
                String quand = debut.format(FORMAT_NOTIF);
                notificationService.notifier(rdv.getClient(), "RENDEZ_VOUS", "Rappel de rendez-vous ⏰",
                        "Rendez-vous avec " + AccesService.nomComplet(rdv.getProfessionnel()) + " le " + quand + ".");
                notificationService.notifier(rdv.getProfessionnel(), "RENDEZ_VOUS", "Rappel de rendez-vous ⏰",
                        "Rendez-vous avec " + AccesService.nomComplet(rdv.getClient()) + " le " + quand + ".");
                rdv.setRappelEnvoye(true);
                nb++;
            }
        }
        return nb;
    }

    // ------------------------------------------------------------------ Outils

    private void annuler(RendezVous rdv, User acteur, User autre) {
        if (rdv.getStatut() != RendezVousStatut.EN_ATTENTE && rdv.getStatut() != RendezVousStatut.CONFIRME) {
            throw new ApiException(HttpStatus.CONFLICT, "RDV_NON_ANNULABLE",
                    "Ce rendez-vous ne peut plus être annulé.");
        }
        Creneau c = rdv.getCreneau();
        LocalDateTime debut = LocalDateTime.of(c.getDate(), c.getHeureDebut());
        if (!debut.isAfter(maintenant())) {
            throw new ApiException(HttpStatus.CONFLICT, "RDV_PASSE",
                    "Ce rendez-vous a déjà commencé ou est passé.");
        }

        rdv.setStatut(RendezVousStatut.ANNULE);
        c.setDisponible(true);   // le créneau est de nouveau proposé

        notificationService.notifier(autre, "RENDEZ_VOUS", "Rendez-vous annulé",
                AccesService.nomComplet(acteur) + " a annulé le rendez-vous du " + debut.format(FORMAT_NOTIF) + ".");
    }

    private static LocalDateTime maintenant() {
        return LocalDateTime.now(JournalRules.FUSEAU);
    }
}
