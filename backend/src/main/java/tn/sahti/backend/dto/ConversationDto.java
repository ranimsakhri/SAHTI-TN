package tn.sahti.backend.dto;

import java.time.LocalDateTime;

public record ConversationDto(
        Long id,
        Long professionnelId,
        String professionnelNom,
        String professionnelType,
        Long clientId,
        String clientNom,
        String dernierMessage,
        LocalDateTime dateDernierMessage,
        long nonLus
) {
}
