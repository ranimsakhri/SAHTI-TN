package tn.sahti.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.sahti.backend.dto.ClientSuiviDto;
import tn.sahti.backend.dto.CreateDemandeRequest;
import tn.sahti.backend.dto.DemandeDto;
import tn.sahti.backend.dto.ReponseDemandeRequest;
import tn.sahti.backend.entity.Conversation;
import tn.sahti.backend.entity.Demande;
import tn.sahti.backend.entity.DemandeStatut;
import tn.sahti.backend.entity.User;
import tn.sahti.backend.exception.ApiException;
import tn.sahti.backend.repository.ConversationRepository;
import tn.sahti.backend.repository.DemandeRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** BF16 : demandes d'accompagnement (côté client) et traitement par le professionnel. */
@Service
@RequiredArgsConstructor
public class DemandeService {

    private final DemandeRepository demandeRepository;
    private final ConversationRepository conversationRepository;
    private final ProfessionnelService professionnelService;
    private final NotificationService notificationService;
    private final AccesService acces;

    // ---------------------------------------------------------------- Client

    @Transactional
    public DemandeDto creer(Authentication authentication, CreateDemandeRequest request) {
        User client = acces.clientPremium(authentication);
        User professionnel = professionnelService.valide(request.professionnelId()).getUser();

        if (demandeRepository.existsByClientIdAndProfessionnelIdAndStatutIn(
                client.getId(), professionnel.getId(),
                List.of(DemandeStatut.EN_ATTENTE, DemandeStatut.ACCEPTEE))) {
            throw new ApiException(HttpStatus.CONFLICT, "DEMANDE_EXISTANTE",
                    "Vous avez déjà une demande en cours ou acceptée avec ce professionnel.");
        }

        Demande demande = demandeRepository.save(Demande.builder()
                .client(client)
                .professionnel(professionnel)
                .objectif(request.objectif().trim())
                .message(request.message() == null ? null : request.message().trim())
                .statut(DemandeStatut.EN_ATTENTE)
                .build());

        notificationService.notifier(professionnel, "DEMANDE", "Nouvelle demande d'accompagnement",
                AccesService.nomComplet(client) + " souhaite être accompagné(e) : " + demande.getObjectif());

        return DemandeDto.from(demande, null);
    }

    @Transactional(readOnly = true)
    public List<DemandeDto> mesDemandes(Authentication authentication) {
        User client = acces.client(authentication);
        Map<Long, Long> conversations = conversationRepository.findAllByClientId(client.getId()).stream()
                .collect(Collectors.toMap(c -> c.getProfessionnel().getId(), Conversation::getId));

        return demandeRepository.findAllByClientIdOrderByCreatedAtDesc(client.getId()).stream()
                .map(d -> DemandeDto.from(d, conversationPour(d, conversations)))
                .toList();
    }

    @Transactional
    public DemandeDto annuler(Authentication authentication, Long id) {
        User client = acces.client(authentication);
        Demande demande = demandeRepository.findByIdAndClientId(id, client.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "DEMANDE_NOT_FOUND",
                        "Demande introuvable."));

        if (demande.getStatut() != DemandeStatut.EN_ATTENTE) {
            throw new ApiException(HttpStatus.CONFLICT, "DEMANDE_TRAITEE",
                    "Seule une demande en attente peut être annulée.");
        }
        demande.setStatut(DemandeStatut.ANNULEE);
        demande.setRepondueAt(LocalDateTime.now(JournalRules.FUSEAU));
        return DemandeDto.from(demande, null);
    }

    // ---------------------------------------------------------- Professionnel

    @Transactional(readOnly = true)
    public List<DemandeDto> inbox(Authentication authentication) {
        User pro = acces.professionnel(authentication);
        Map<Long, Long> conversations = conversationRepository.findAllByProfessionnelId(pro.getId()).stream()
                .collect(Collectors.toMap(c -> c.getClient().getId(), Conversation::getId));

        return demandeRepository.findAllByProfessionnelIdOrderByCreatedAtDesc(pro.getId()).stream()
                .map(d -> DemandeDto.from(d, conversationPourClient(d, conversations)))
                .toList();
    }

    @Transactional
    public DemandeDto accepter(Authentication authentication, Long id, ReponseDemandeRequest request) {
        User pro = acces.professionnel(authentication);
        Demande demande = demandeEnAttente(pro, id);

        demande.setStatut(DemandeStatut.ACCEPTEE);
        demande.setReponse(texte(request));
        demande.setRepondueAt(LocalDateTime.now(JournalRules.FUSEAU));

        // La messagerie s'ouvre à l'acceptation (une seule conversation par couple client / professionnel)
        Conversation conversation = conversationRepository
                .findByClientIdAndProfessionnelId(demande.getClient().getId(), pro.getId())
                .orElseGet(() -> conversationRepository.save(Conversation.builder()
                        .client(demande.getClient())
                        .professionnel(pro)
                        .build()));

        notificationService.notifier(demande.getClient(), "DEMANDE", "Demande acceptée ✅",
                AccesService.nomComplet(pro) + " a accepté votre demande. Vous pouvez maintenant échanger "
                        + "par messagerie et prendre rendez-vous.");

        return DemandeDto.from(demande, conversation.getId());
    }

    @Transactional
    public DemandeDto refuser(Authentication authentication, Long id, ReponseDemandeRequest request) {
        User pro = acces.professionnel(authentication);
        Demande demande = demandeEnAttente(pro, id);

        demande.setStatut(DemandeStatut.REFUSEE);
        demande.setReponse(texte(request));
        demande.setRepondueAt(LocalDateTime.now(JournalRules.FUSEAU));

        notificationService.notifier(demande.getClient(), "DEMANDE", "Demande refusée",
                AccesService.nomComplet(pro) + " ne peut pas donner suite à votre demande."
                        + (demande.getReponse() == null ? "" : " Motif : " + demande.getReponse()));

        return DemandeDto.from(demande, null);
    }

    /** Clients avec une demande acceptée : utile pour leur envoyer un plan ou un programme. */
    @Transactional(readOnly = true)
    public List<ClientSuiviDto> clientsSuivis(Authentication authentication) {
        User pro = acces.professionnel(authentication);
        Map<Long, Long> conversations = conversationRepository.findAllByProfessionnelId(pro.getId()).stream()
                .collect(Collectors.toMap(c -> c.getClient().getId(), Conversation::getId));

        return demandeRepository.findAllByProfessionnelIdAndStatutOrderByCreatedAtDesc(
                        pro.getId(), DemandeStatut.ACCEPTEE).stream()
                .map(Demande::getClient)
                .collect(Collectors.toMap(User::getId, Function.identity(), (a, b) -> a,
                        java.util.LinkedHashMap::new))
                .values().stream()
                .map(c -> new ClientSuiviDto(c.getId(), c.getNom(), c.getPrenom(), c.getEmail(),
                        conversations.get(c.getId())))
                .toList();
    }

    /** Un professionnel ne peut agir que pour un client dont il a accepté la demande. */
    @Transactional(readOnly = true)
    public void exigerClientSuivi(User pro, Long clientId) {
        if (!demandeRepository.existsByClientIdAndProfessionnelIdAndStatut(
                clientId, pro.getId(), DemandeStatut.ACCEPTEE)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "CLIENT_NON_SUIVI",
                    "Ce client n'a pas de demande acceptée avec vous.");
        }
    }

    // ------------------------------------------------------------------ Outils

    private Demande demandeEnAttente(User pro, Long id) {
        Demande demande = demandeRepository.findByIdAndProfessionnelId(id, pro.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "DEMANDE_NOT_FOUND",
                        "Demande introuvable."));
        if (demande.getStatut() != DemandeStatut.EN_ATTENTE) {
            throw new ApiException(HttpStatus.CONFLICT, "DEMANDE_TRAITEE",
                    "Cette demande a déjà été traitée.");
        }
        return demande;
    }

    private static Long conversationPour(Demande d, Map<Long, Long> conversationsParPro) {
        return d.getStatut() == DemandeStatut.ACCEPTEE
                ? conversationsParPro.get(d.getProfessionnel().getId())
                : null;
    }

    private static Long conversationPourClient(Demande d, Map<Long, Long> conversationsParClient) {
        return d.getStatut() == DemandeStatut.ACCEPTEE
                ? conversationsParClient.get(d.getClient().getId())
                : null;
    }

    private static String texte(ReponseDemandeRequest request) {
        if (request == null || request.reponse() == null || request.reponse().isBlank()) {
            return null;
        }
        return request.reponse().trim();
    }
}
