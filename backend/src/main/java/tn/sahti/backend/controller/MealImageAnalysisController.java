package tn.sahti.backend.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import tn.sahti.backend.dto.MealAiEstimateDto;
import tn.sahti.backend.service.MealImageAnalysisService;
import tn.sahti.backend.service.PlusService;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
@PreAuthorize("hasRole('CLIENT')")
public class MealImageAnalysisController {
    private final MealImageAnalysisService analysisService;
    private final PlusService plusService;

    @PostMapping(value = "/estimate-meal", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public MealAiEstimateDto estimateMeal(Authentication authentication,
            @RequestPart("image") MultipartFile image) {
        plusService.requirePremiumAccess(authentication);
        return analysisService.estimate(image);
    }
}
