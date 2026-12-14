package tn.sahti.backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

public record CreatePlanRequest(
        @NotNull Long clientId,
        @NotBlank @Size(max = 150) String titre,
        @Size(max = 2000) String conseils,
        LocalDate dateDebut,
        LocalDate dateFin,
        @NotEmpty @Size(max = 60) List<PlanDto.@Valid Ligne> lignes
) {
}
