package tn.sahti.backend.dto;

public record MealAiEstimateDto(
        String name,
        double quantityGrams,
        double caloriesPer100g,
        int estimatedCalories,
        double confidence,
        String note
) {}
