package tn.sahti.backend.dto;

/** Client suivi par un professionnel (demande acceptée) : sert à lui envoyer un plan ou un programme. */
public record ClientSuiviDto(
        Long id,
        String nom,
        String prenom,
        String email,
        Long conversationId
) {
}
