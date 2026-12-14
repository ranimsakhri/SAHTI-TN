package tn.sahti.backend.dto;

import java.math.BigDecimal;
import java.util.List;

public record AiAnalysisDto(
        Long analysisId,
        String mode,
        String dishName,
        List<Item> items,
        BigDecimal totalCalories,
        double confidence,
        List<String> unrecognized,
        String disclaimer
) {
    public record Item(Long foodId, String foodName, BigDecimal quantityGrams,
                       BigDecimal calories, double confidence) {
    }
}
