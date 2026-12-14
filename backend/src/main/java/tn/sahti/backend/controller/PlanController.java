package tn.sahti.backend.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import tn.sahti.backend.dto.CreatePlanRequest;
import tn.sahti.backend.dto.PlanDto;
import tn.sahti.backend.entity.PlanKind;
import tn.sahti.backend.service.PlanService;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class PlanController {

    private final PlanService planService;

    // --- Client (Premium) ---
    @GetMapping("/api/nutrition-plans/mine")
    @PreAuthorize("hasRole('CLIENT')")
    public List<PlanDto> mesPlansAlimentaires(Authentication authentication) {
        return planService.mesPlans(authentication, PlanKind.NUTRITION);
    }

    @GetMapping("/api/workout-plans/mine")
    @PreAuthorize("hasRole('CLIENT')")
    public List<PlanDto> mesProgrammesSportifs(Authentication authentication) {
        return planService.mesPlans(authentication, PlanKind.SPORT);
    }

    // --- Professionnels (utilisés par le Web) ---
    @PostMapping("/api/nutrition-plans")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('NUTRITIONNISTE')")
    public PlanDto creerPlanAlimentaire(Authentication authentication, @Valid @RequestBody CreatePlanRequest request) {
        return planService.creer(authentication, PlanKind.NUTRITION, request);
    }

    @PostMapping("/api/workout-plans")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('COACH')")
    public PlanDto creerProgrammeSportif(Authentication authentication, @Valid @RequestBody CreatePlanRequest request) {
        return planService.creer(authentication, PlanKind.SPORT, request);
    }
}
