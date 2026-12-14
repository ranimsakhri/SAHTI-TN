package tn.sahti.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import tn.sahti.backend.dto.ActiviteRequest;
import tn.sahti.backend.dto.ActiviteResponse;
import tn.sahti.backend.entity.Activite;
import tn.sahti.backend.entity.User;
import tn.sahti.backend.repository.ActiviteRepository;
import tn.sahti.backend.repository.UserRepository;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ActiviteService {

    private final ActiviteRepository activiteRepository;
    private final UserRepository userRepository;

    private User utilisateurConnecte() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur introuvable"));
    }

    @Transactional
    public ActiviteResponse ajouterActivite(ActiviteRequest request) {

        User user = utilisateurConnecte();

        // Règle : on ne saisit une activité que pour aujourd'hui
        LocalDate date = request.getDate() == null ? JournalRules.aujourdhui() : request.getDate();
        JournalRules.exigerAujourdhui(date);

        Activite activite = Activite.builder()
                .type(request.getType().trim())
                .duree(request.getDuree())
                .caloriesDepensees(request.getCaloriesDepensees())
                .dateEnregistrement(date)
                .user(user)
                .build();

        return convertirEnResponse(activiteRepository.save(activite));
    }

    // Activités d'un jour donné (aujourd'hui par défaut) : consultation autorisée pour les jours passés
    @Transactional(readOnly = true)
    public List<ActiviteResponse> recupererActivites(LocalDate date) {

        User user = utilisateurConnecte();
        LocalDate jour = date == null ? JournalRules.aujourdhui() : date;

        return activiteRepository
                .findAllByUser_IdAndDateEnregistrementOrderByIdDesc(user.getId(), jour)
                .stream()
                .map(this::convertirEnResponse)
                .toList();
    }

    // Modification d'une activité : uniquement le jour même (comme les repas du jour)
    @Transactional
    public ActiviteResponse modifierActivite(Long id, ActiviteRequest request) {

        User user = utilisateurConnecte();

        Activite activite = activiteRepository
                .findByIdAndUser_Id(id, user.getId())
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Activité introuvable"));

        // Règle : seules les activités du jour courant peuvent être modifiées
        JournalRules.exigerAujourdhui(activite.getDateEnregistrement());

        // La date d'une activité ne change jamais
        if (request.getDate() != null && !request.getDate().equals(activite.getDateEnregistrement())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La date de l'activité ne peut pas être modifiée");
        }

        activite.setType(request.getType().trim());
        activite.setDuree(request.getDuree());
        activite.setCaloriesDepensees(request.getCaloriesDepensees());

        return convertirEnResponse(activiteRepository.save(activite));
    }

    @Transactional
    public void supprimerActivite(Long id) {

        User user = utilisateurConnecte();

        Activite activite = activiteRepository
                .findByIdAndUser_Id(id, user.getId())
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Activité introuvable"));

        JournalRules.exigerAujourdhui(activite.getDateEnregistrement());

        activiteRepository.delete(activite);
    }

    private ActiviteResponse convertirEnResponse(Activite activite) {

        return ActiviteResponse.builder()
                .id(activite.getId())
                .type(activite.getType())
                .duree(activite.getDuree())
                .caloriesDepensees(activite.getCaloriesDepensees())
                .dateEnregistrement(activite.getDateEnregistrement())
                .modifiable(JournalRules.estModifiable(activite.getDateEnregistrement()))
                .build();
    }
}
