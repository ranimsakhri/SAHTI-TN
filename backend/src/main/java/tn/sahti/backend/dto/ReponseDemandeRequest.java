package tn.sahti.backend.dto;

import jakarta.validation.constraints.Size;

/** Réponse (facultative) du professionnel lorsqu'il accepte ou refuse une demande. */
public record ReponseDemandeRequest(
        @Size(max = 500, message = "La réponse ne doit pas dépasser 500 caractères") String reponse
) {
}
