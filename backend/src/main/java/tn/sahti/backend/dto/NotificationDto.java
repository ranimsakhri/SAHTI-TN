package tn.sahti.backend.dto;

import tn.sahti.backend.entity.Notification;

import java.time.LocalDateTime;

public record NotificationDto(Long id, String type, String titre, String message, boolean lue,
                              LocalDateTime dateCreation) {
    public static NotificationDto from(Notification n) {
        return new NotificationDto(n.getId(), n.getType(), n.getTitre(), n.getMessage(),
                Boolean.TRUE.equals(n.getLue()), n.getCreatedAt());
    }
}
