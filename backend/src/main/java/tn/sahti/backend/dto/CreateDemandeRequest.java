package tn.sahti.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateDemandeRequest(
        @NotNull(message = "Le professionnel est obligatoire") Long professionnelId,
        @NotBlank(message = "L'objectif est obligatoire")
        @Size(max = 150, message = "L'objectif ne doit pas dépasser 150 caractères") String objectif,
        @Size(max = 500, message = "Le message ne doit pas dépasser 500 caractères") String message
) {
}
