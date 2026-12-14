package tn.sahti.backend.dto;

import tn.sahti.backend.entity.Message;

import java.time.LocalDateTime;

/** expediteurRole : CLIENT, NUTRITIONNISTE ou COACH. */
public record MessageDto(
        Long id,
        String contenu,
        String expediteurRole,
        LocalDateTime dateEnvoi,
        boolean lu
) {
    public static MessageDto from(Message m) {
        return new MessageDto(m.getId(), m.getContenu(), m.getExpediteur().getRole().name(),
                m.getDateEnvoi(), Boolean.TRUE.equals(m.getLu()));
    }
}
