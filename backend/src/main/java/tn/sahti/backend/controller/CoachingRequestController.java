package tn.sahti.backend.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import tn.sahti.backend.dto.CoachingRequestDto;
import tn.sahti.backend.dto.CreateCoachingRequest;
import tn.sahti.backend.dto.ReviewCoachingRequest;
import tn.sahti.backend.service.CoachingRequestService;

import java.util.List;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

@RestController
@RequestMapping("/api/coaching-requests")
@RequiredArgsConstructor
public class CoachingRequestController {

    private final CoachingRequestService coachingRequestService;

    @PostMapping("/batch")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('CLIENT')")
    public List<CoachingRequestDto> createBatch(Authentication authentication, @Valid @RequestBody BatchRequest request) {
        return coachingRequestService.createBatch(authentication, request.requests());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('CLIENT')")
    public CoachingRequestDto create(
            Authentication authentication,
            @Valid @RequestBody CreateCoachingRequest request
    ) {
        return coachingRequestService.create(authentication, request);
    }

    @GetMapping("/inbox")
    @PreAuthorize("hasAnyRole('COACH', 'NUTRITIONNISTE')")
    public List<CoachingRequestDto> inbox(Authentication authentication) {
        return coachingRequestService.inbox(authentication);
    }

    @GetMapping("/mine")
    @PreAuthorize("hasRole('CLIENT')")
    public List<CoachingRequestDto> mine(Authentication authentication) { return coachingRequestService.mine(authentication); }

    @PatchMapping("/{id}/consent")
    @PreAuthorize("hasRole('CLIENT')")
    public CoachingRequestDto consent(Authentication authentication, @PathVariable Long id, @RequestBody ConsentRequest request) {
        return coachingRequestService.setConsent(authentication, id, request.consentGiven());
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('COACH', 'NUTRITIONNISTE')")
    public CoachingRequestDto review(Authentication authentication, @PathVariable Long id, @Valid @RequestBody ReviewCoachingRequest request) {
        return coachingRequestService.review(authentication, id, request.status());
    }

    public record ConsentRequest(boolean consentGiven) {}
    public record BatchRequest(@NotEmpty @Size(max = 2) List<@Valid CreateCoachingRequest> requests) {}
}
