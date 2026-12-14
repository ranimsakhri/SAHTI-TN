
package tn.sahti.backend.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import tn.sahti.backend.dto.*;
import tn.sahti.backend.service.AbonnementService;

import java.util.List;

@RestController
@RequestMapping("/api/abonnements")
@RequiredArgsConstructor
public class AbonnementController {

    private final AbonnementService abonnementService;

    // Consulter mon abonnement
    @GetMapping("/mon-abonnement")
    public ResponseEntity<AbonnementResponse> monAbonnement(
            Authentication authentication) {

        return ResponseEntity.ok(
                abonnementService.monAbonnement(authentication)
        );
    }

    // Souscrire à Premium
    @PostMapping("/souscrire")
    public ResponseEntity<SouscriptionResponse> souscrire(
            Authentication authentication,
            @Valid @RequestBody SouscriptionRequest request) {

        return ResponseEntity.ok(
                abonnementService.souscrire(authentication, request)
        );
    }

    // Annuler le renouvellement automatique
    @PostMapping("/annuler")
    public ResponseEntity<AbonnementResponse> annuler(
            Authentication authentication) {

        return ResponseEntity.ok(
                abonnementService.annuler(authentication)
        );
    }

    // Historique des paiements
    @GetMapping("/paiements")
    public ResponseEntity<List<PaiementResponse>> paiements(
            Authentication authentication) {

        return ResponseEntity.ok(
                abonnementService.paiements(authentication)
        );
    }
}
