package tn.sahti.backend.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import tn.sahti.backend.entity.MealType;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateMealRequest(
        Long foodId,
        @Size(max = 120) String customFoodName,
        @DecimalMin("0.0") @DecimalMax("1000.0") BigDecimal customCaloriesPer100g,
        @NotNull MealType type,
        @NotNull LocalDate date,
        @NotNull @DecimalMin("1.0") @DecimalMax("5000.0") BigDecimal quantityGrams
) {
}
