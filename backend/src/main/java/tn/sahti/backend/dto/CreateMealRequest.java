package tn.sahti.backend.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import tn.sahti.backend.entity.MealType;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Ancien format de saisie : un seul aliment + une quantité (utilisé par /api/meals). */
public record CreateMealRequest(
        @NotNull(message = "L'aliment est obligatoire") Long foodId,
        @NotNull(message = "Le type de repas est obligatoire") MealType type,
        @NotNull(message = "La date est obligatoire") LocalDate date,
        @NotNull(message = "La quantité est obligatoire")
        @DecimalMin("1.0") @DecimalMax("5000.0") BigDecimal quantityGrams
) {
}
