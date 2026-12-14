package tn.sahti.backend.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import tn.sahti.backend.dto.CreateRendezVousRequest;
import tn.sahti.backend.dto.RendezVousDto;
import tn.sahti.backend.service.RendezVousService;

import java.util.List;

/** BF18 : rendez-vous du client. */
@RestController
@RequestMapping("/api/rendez-vous")
@RequiredArgsConstructor
@PreAuthorize("hasRole('CLIENT')")
public class RendezVousController {

    private final RendezVousService rendezVousService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RendezVousDto reserver(Authentication authentication, @Valid @RequestBody CreateRendezVousRequest request) {
        return rendezVousService.reserver(authentication, request);
    }

    @GetMapping
    public List<RendezVousDto> mesRendezVous(Authentication authentication) {
        return rendezVousService.mesRendezVous(authentication);
    }

    @PutMapping("/{id}/annuler")
    public RendezVousDto annuler(Authentication authentication, @PathVariable Long id) {
        return rendezVousService.annulerParClient(authentication, id);
    }
}
