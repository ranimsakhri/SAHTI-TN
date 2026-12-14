package tn.sahti.backend.dto;

import java.util.List;

public record AiPlanProposalDto(
        int caloriesCibles,
        String source,
        List<Meal> repas,
        List<String> conseils,
        boolean validationRecommandee,
        String avertissement
) {
    public record Meal(String type, String description, int calories) {
    }
}
