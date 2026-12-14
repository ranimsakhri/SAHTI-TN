package tn.sahti.backend.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateRendezVousRequest(
        @NotNull(message = "Le créneau est obligatoire") Long creneauId,
        @Size(max = 300, message = "Le motif ne doit pas dépasser 300 caractères") String motif
) {
}
