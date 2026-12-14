package tn.sahti.backend.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import tn.sahti.backend.dto.CreateMealLogRequest;
import tn.sahti.backend.dto.MealLogDto;
import tn.sahti.backend.service.JournalRules;
import tn.sahti.backend.service.MealLogService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/meal-logs")
@RequiredArgsConstructor
@PreAuthorize("hasRole('CLIENT')")
public class MealLogController {

    private final MealLogService mealLogService;

    @GetMapping
    public List<MealLogDto> list(Authentication authentication,
                                 @RequestParam(required = false) LocalDate date) {
        return mealLogService.list(authentication, date == null ? JournalRules.aujourdhui() : date);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MealLogDto create(Authentication authentication, @Valid @RequestBody CreateMealLogRequest request) {
        return mealLogService.create(authentication, request);
    }

    @PutMapping("/{id}")
    public MealLogDto update(
            Authentication authentication,
            @PathVariable Long id,
            @Valid @RequestBody CreateMealLogRequest request
    ) {
        return mealLogService.update(authentication, id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(Authentication authentication, @PathVariable Long id) {
        mealLogService.delete(authentication, id);
    }
}
