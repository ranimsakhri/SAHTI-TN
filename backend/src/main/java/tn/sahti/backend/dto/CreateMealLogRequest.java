package tn.sahti.backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import tn.sahti.backend.entity.MealType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record CreateMealLogRequest(
        @NotBlank(message = "Le nom du plat est obligatoire") @Size(max = 120) String name,
        @NotNull(message = "Le type de repas est obligatoire") MealType type,
        @NotNull(message = "La date est obligatoire") LocalDate date,
        String source,
        Long analysisId,
        @NotEmpty(message = "Ajoutez au moins un ingrédient") @Size(max = 40) List<@Valid Item> items
) {
    public record Item(
            @NotNull Long foodId,
            @NotNull @DecimalMin("1.0") @DecimalMax("5000.0") BigDecimal quantityGrams
    ) {
    }
}
