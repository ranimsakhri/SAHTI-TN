package tn.sahti.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.sahti.backend.dto.ConversationDto;
import tn.sahti.backend.dto.MessageDto;
import tn.sahti.backend.dto.SendMessageRequest;
import tn.sahti.backend.entity.Conversation;
import tn.sahti.backend.entity.Message;
import tn.sahti.backend.entity.Role;
import tn.sahti.backend.entity.User;
import tn.sahti.backend.exception.ApiException;
import tn.sahti.backend.repository.ConversationRepository;
import tn.sahti.backend.repository.MessageRepository;
import tn.sahti.backend.repository.NotificationRepository;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/** BF17 : messagerie privée client ↔ professionnel (conversation ouverte à l'acceptation d'une demande). */
@Service
@RequiredArgsConstructor
public class MessagerieService {

    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;
    private final NotificationRepository notificationRepository;
    private final NotificationService notificationService;
    private final AccesService acces;

    @Transactional(readOnly = true)
    public List<ConversationDto> conversations(Authentication authentication) {
        User user = participant(authentication);

        List<Conversation> conversations = user.getRole() == Role.CLIENT
                ? conversationRepository.findAllByClientId(user.getId())
                : conversationRepository.findAllByProfessionnelId(user.getId());

        return conversations.stream()
                .map(c -> versDto(c, user))
                .sorted(Comparator.comparing(ConversationDto::dateDernierMessage,
                        Comparator.nullsLast(Comparator.<LocalDateTime>reverseOrder())))
                .toList();
    }

    /** Lire une conversation marque comme lus les messages de l'autre participant. */
    @Transactional
    public List<MessageDto> messages(Authentication authentication, Long conversationId) {
        User user = participant(authentication);
        Conversation conversation = conversationDe(user, conversationId);

        messageRepository.findAllByConversationIdAndExpediteurIdNotAndLuFalse(conversation.getId(), user.getId())
                .forEach(m -> m.setLu(true));

        return messageRepository.findAllByConversationIdOrderByDateEnvoiAscIdAsc(conversation.getId()).stream()
                .map(MessageDto::from)
                .toList();
    }

    @Transactional
    public MessageDto envoyer(Authentication authentication, Long conversationId, SendMessageRequest request) {
        User user = participant(authentication);
        Conversation conversation = conversationDe(user, conversationId);

        Message message = messageRepository.save(Message.builder()
                .conversation(conversation)
                .expediteur(user)
                .contenu(request.contenu().trim())
                .dateEnvoi(LocalDateTime.now(JournalRules.FUSEAU))
                .lu(false)
                .build());

        User destinataire = user.getRole() == Role.CLIENT ? conversation.getProfessionnel() : conversation.getClient();
        String titre = "Nouveau message de " + AccesService.nomComplet(user);

        // Une seule notification non lue par expéditeur : évite d'en créer une par message
        if (!notificationRepository.existsByUserIdAndTypeAndTitreAndLueFalse(destinataire.getId(), "MESSAGE", titre)) {
            notificationService.notifier(destinataire, "MESSAGE", titre, extrait(message.getContenu()));
        }
        return MessageDto.from(message);
    }

    // ------------------------------------------------------------------ Outils

    /** Client Premium ou professionnel. Un client dont l'abonnement a expiré n'accède plus à la messagerie. */
    private User participant(Authentication authentication) {
        User user = acces.utilisateur(authentication);
        if (user.getRole() == Role.CLIENT) {
            return acces.clientPremium(authentication);
        }
        if (!AccesService.estProfessionnel(user)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", "Accès refusé.");
        }
        return user;
    }

    private Conversation conversationDe(User user, Long id) {
        Optional<Conversation> conversation = conversationRepository.findById(id)
                .filter(c -> c.getClient().getId().equals(user.getId())
                        || c.getProfessionnel().getId().equals(user.getId()));
        return conversation.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "CONVERSATION_NOT_FOUND",
                "Conversation introuvable."));
    }

    private ConversationDto versDto(Conversation c, User moi) {
        Optional<Message> dernier = messageRepository.findFirstByConversationIdOrderByDateEnvoiDescIdDesc(c.getId());
        long nonLus = messageRepository.countByConversationIdAndExpediteurIdNotAndLuFalse(c.getId(), moi.getId());
        User pro = c.getProfessionnel();
        User client = c.getClient();
        return new ConversationDto(
                c.getId(),
                pro.getId(),
                AccesService.nomComplet(pro),
                pro.getRole().name(),
                client.getId(),
                AccesService.nomComplet(client),
                dernier.map(m -> extrait(m.getContenu())).orElse(null),
                dernier.map(Message::getDateEnvoi).orElse(c.getCreatedAt()),
                nonLus
        );
    }

    private static String extrait(String contenu) {
        return contenu.length() <= 120 ? contenu : contenu.substring(0, 117) + "...";
    }
}
