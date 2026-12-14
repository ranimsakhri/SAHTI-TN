package tn.sahti.backend.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import tn.sahti.backend.dto.AiAnalysisDto;
import tn.sahti.backend.dto.AiPlanProposalDto;
import tn.sahti.backend.service.AiFoodService;
import tn.sahti.backend.service.AiPlanService;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
@PreAuthorize("hasRole('CLIENT')")
public class AiController {

    private final AiFoodService aiFoodService;
    private final AiPlanService aiPlanService;

    // BF11 : analyse d'une photo de plat (Premium)
    @PostMapping(value = "/analyze-food", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public AiAnalysisDto analyzeFood(Authentication authentication,
                                     @RequestPart("image") MultipartFile image) {
        return aiFoodService.analyser(authentication, image);
    }

    // BF26 : proposition indicative de plan nutritionnel (Premium)
    @PostMapping("/nutrition-plan-proposal")
    public AiPlanProposalDto nutritionPlanProposal(Authentication authentication) {
        return aiPlanService.proposer(authentication);
    }
}
