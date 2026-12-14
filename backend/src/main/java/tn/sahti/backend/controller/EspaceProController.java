package tn.sahti.backend.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import tn.sahti.backend.dto.*;
import tn.sahti.backend.service.DemandeService;
import tn.sahti.backend.service.HistoriqueService;
import tn.sahti.backend.service.RendezVousService;

import java.util.List;

/**
 * Espace du professionnel (nutritionniste / coach) : demandes reçues, clients suivis, disponibilités,
 * rendez-vous et suivi de la progression d'un client. Consommé par l'application web.
 * La messagerie est partagée : voir {@link ConversationController}.
 */
@RestController
@RequestMapping("/api/pro")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('NUTRITIONNISTE', 'COACH')")
public class EspaceProController {

    private final DemandeService demandeService;
    private final RendezVousService rendezVousService;
    private final HistoriqueService historiqueService;

    // --- Demandes d'accompagnement
    @GetMapping("/demandes")
    public List<DemandeDto> demandes(Authentication authentication) {
        return demandeService.inbox(authentication);
    }

    @PutMapping("/demandes/{id}/accepter")
    public DemandeDto accepter(Authentication authentication, @PathVariable Long id,
                               @Valid @RequestBody(required = false) ReponseDemandeRequest request) {
        return demandeService.accepter(authentication, id, request);
    }

    @PutMapping("/demandes/{id}/refuser")
    public DemandeDto refuser(Authentication authentication, @PathVariable Long id,
                              @Valid @RequestBody(required = false) ReponseDemandeRequest request) {
        return demandeService.refuser(authentication, id, request);
    }

    // --- Clients suivis
    @GetMapping("/clients")
    public List<ClientSuiviDto> clients(Authentication authentication) {
        return demandeService.clientsSuivis(authentication);
    }

    @GetMapping("/clients/{clientId}/progress")
    public HistoriqueDto progression(Authentication authentication, @PathVariable Long clientId,
                                     @RequestParam(defaultValue = "30") int jours) {
        return historiqueService.historiqueDuClient(authentication, clientId, jours);
    }

    // --- Disponibilités
    @GetMapping("/creneaux")
    public List<CreneauDto> creneaux(Authentication authentication) {
        return rendezVousService.mesCreneaux(authentication);
    }

    @PostMapping("/creneaux")
    @ResponseStatus(HttpStatus.CREATED)
    public CreneauDto ajouterCreneau(Authentication authentication, @Valid @RequestBody CreateCreneauRequest request) {
        return rendezVousService.ajouterCreneau(authentication, request);
    }

    @DeleteMapping("/creneaux/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerCreneau(Authentication authentication, @PathVariable Long id) {
        rendezVousService.supprimerCreneau(authentication, id);
    }

    // --- Rendez-vous
    @GetMapping("/rendez-vous")
    public List<RendezVousDto> rendezVous(Authentication authentication) {
        return rendezVousService.rendezVousDuProfessionnel(authentication);
    }

    @PutMapping("/rendez-vous/{id}/annuler")
    public RendezVousDto annulerRendezVous(Authentication authentication, @PathVariable Long id) {
        return rendezVousService.annulerParProfessionnel(authentication, id);
    }
}
