package tn.sahti.backend.dto;

import tn.sahti.backend.entity.MealLog;
import tn.sahti.backend.service.JournalRules;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record MealLogDto(
        Long id,
        String name,
        String type,
        LocalDate date,
        String source,
        BigDecimal totalCalories,
        boolean editable,
        List<ItemDto> items
) {
    public record ItemDto(Long foodId, String foodName, BigDecimal quantityGrams, BigDecimal calories) {
    }

    public static MealLogDto from(MealLog meal) {
        var items = meal.getItems().stream()
                .map(i -> new ItemDto(i.getFood().getId(), i.getFood().getName(),
                        i.getQuantityGrams(), i.getCalories()))
                .toList();
        BigDecimal total = items.stream().map(ItemDto::calories).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new MealLogDto(meal.getId(), meal.getName(), meal.getType().name(), meal.getDate(),
                meal.getSource(), total, JournalRules.estModifiable(meal.getDate()), items);
    }
}
