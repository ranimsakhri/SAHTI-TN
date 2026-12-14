package tn.sahti.backend.dto;
import java.util.List;
public final class AiDtos {
    private AiDtos() {}
    public record DetectedFoodDto(Long id,String name,double quantityGrams,int calories) {}
    public record FoodAnalysisDto(List<DetectedFoodDto> foods,int estimatedCalories,double confidence,String message) {}
    public record AiMealSuggestion(String day,String meal,String name,String suggestion) {}
    public record NutritionSuggestionDto(String title,String summary,int durationDays,List<AiMealSuggestion> meals,String disclaimer) {}
    public record ConfirmSuggestionRequest(String title,String details,int durationDays) {}
    public record AiPlanConsentRequest(boolean acceptedPrivacy) {}
}
