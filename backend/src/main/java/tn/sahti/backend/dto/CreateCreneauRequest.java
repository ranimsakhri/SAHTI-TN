package tn.sahti.backend.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;

public record CreateCreneauRequest(
        @NotNull(message = "La date est obligatoire") LocalDate date,
        @NotNull(message = "L'heure de début est obligatoire") LocalTime heureDebut,
        @NotNull(message = "L'heure de fin est obligatoire") LocalTime heureFin
) {
}
