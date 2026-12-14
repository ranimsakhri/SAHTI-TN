package tn.sahti.backend.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import tn.sahti.backend.dto.NotificationDto;
import tn.sahti.backend.service.NotificationService;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    public List<NotificationDto> list(Authentication authentication) {
        return notificationService.mesNotifications(authentication);
    }

    @PutMapping("/{id}/lue")
    public NotificationDto marquerLue(Authentication authentication, @PathVariable Long id) {
        return notificationService.marquerLue(authentication, id);
    }

    @PutMapping("/lire-tout")
    public List<NotificationDto> toutMarquerLu(Authentication authentication) {
        notificationService.toutMarquerLu(authentication);
        return notificationService.mesNotifications(authentication);
    }
}
