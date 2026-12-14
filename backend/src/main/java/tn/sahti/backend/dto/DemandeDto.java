package tn.sahti.backend.dto;

import tn.sahti.backend.entity.Demande;

import java.time.LocalDateTime;

/**
 * Demande d'accompagnement. Les champs professionnel* servent au mobile (client),
 * les champs client* à l'espace professionnel (web).
 */
public record DemandeDto(
        Long id,
        Long professionnelId,
        String professionnelNom,
        String professionnelType,
        Long clientId,
        String clientNom,
        String clientEmail,
        String objectif,
        String message,
        String statut,
        String reponse,
        LocalDateTime dateCreation,
        Long conversationId
) {
    public static DemandeDto from(Demande d, Long conversationId) {
        var pro = d.getProfessionnel();
        var client = d.getClient();
        return new DemandeDto(
                d.getId(),
                pro.getId(),
                pro.getPrenom() + " " + pro.getNom(),
                pro.getRole().name(),
                client.getId(),
                client.getPrenom() + " " + client.getNom(),
                client.getEmail(),
                d.getObjectif(),
                d.getMessage(),
                d.getStatut().name(),
                d.getReponse(),
                d.getCreatedAt(),
                conversationId
        );
    }
}
