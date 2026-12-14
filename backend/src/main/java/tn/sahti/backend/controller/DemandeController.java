package tn.sahti.backend.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import tn.sahti.backend.dto.CreateDemandeRequest;
import tn.sahti.backend.dto.DemandeDto;
import tn.sahti.backend.service.DemandeService;

import java.util.List;

/** BF16 : demandes d'accompagnement du client. */
@RestController
@RequestMapping("/api/demandes")
@RequiredArgsConstructor
@PreAuthorize("hasRole('CLIENT')")
public class DemandeController {

    private final DemandeService demandeService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DemandeDto creer(Authentication authentication, @Valid @RequestBody CreateDemandeRequest request) {
        return demandeService.creer(authentication, request);
    }

    @GetMapping
    public List<DemandeDto> mesDemandes(Authentication authentication) {
        return demandeService.mesDemandes(authentication);
    }

    @PutMapping("/{id}/annuler")
    public DemandeDto annuler(Authentication authentication, @PathVariable Long id) {
        return demandeService.annuler(authentication, id);
    }
}
