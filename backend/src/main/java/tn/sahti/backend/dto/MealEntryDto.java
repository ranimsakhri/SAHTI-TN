package tn.sahti.backend.dto;

import tn.sahti.backend.entity.MealEntry;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

public record MealEntryDto(
        Long id,
        Long foodId,
        String foodName,
        String type,
        LocalDate date,
        BigDecimal quantityGrams,
        BigDecimal caloriesEstimated
) {
    public static MealEntryDto from(MealEntry entry) {
        BigDecimal caloriesPer100g = entry.getFood() == null
                ? entry.getCustomCaloriesPer100g()
                : entry.getFood().getCaloriesPer100g();
        BigDecimal calories = caloriesPer100g == null
                ? null
                : caloriesPer100g
                        .multiply(entry.getQuantityGrams())
                        .divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP);
        return new MealEntryDto(
                entry.getId(),
                entry.getFood() == null ? null : entry.getFood().getId(),
                entry.getFood() == null
                        ? (entry.getCustomFoodName() == null ? "Aliment personnalisé" : entry.getCustomFoodName())
                        : entry.getFood().getName(),
                entry.getType().name(),
                entry.getDate(),
                entry.getQuantityGrams(),
                calories
        );
    }
}
