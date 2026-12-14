package tn.sahti.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tn.sahti.backend.dto.NotificationDto;
import tn.sahti.backend.entity.Notification;
import tn.sahti.backend.entity.User;
import tn.sahti.backend.repository.NotificationRepository;
import tn.sahti.backend.repository.UserRepository;

import java.util.List;

/** BF21 : notifications (abonnement, plans, messages, rendez-vous…). */
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    /** Point d'entrée pour les autres services (plans, rendez-vous, messagerie…). */
    @Transactional
    public void notifier(User destinataire, String type, String titre, String message) {
        notificationRepository.save(Notification.builder()
                .user(destinataire).type(type).titre(titre).message(message).build());
    }

    @Transactional(readOnly = true)
    public List<NotificationDto> mesNotifications(Authentication authentication) {
        return notificationRepository.findTop100ByUserIdOrderByCreatedAtDesc(current(authentication).getId())
                .stream().map(NotificationDto::from).toList();
    }

    @Transactional
    public NotificationDto marquerLue(Authentication authentication, Long id) {
        Notification n = notificationRepository.findByIdAndUserId(id, current(authentication).getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Notification introuvable"));
        n.setLue(true);
        return NotificationDto.from(n);
    }

    @Transactional
    public void toutMarquerLu(Authentication authentication) {
        notificationRepository.findAllByUserIdAndLueFalse(current(authentication).getId())
                .forEach(n -> n.setLue(true));
    }

    private User current(Authentication authentication) {
        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Compte introuvable"));
    }
}
