package tn.sahti.backend.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tn.sahti.backend.dto.HistoriqueDto;
import tn.sahti.backend.service.HistoriqueService;

/** Historique avancé et progression du client (Premium) : GET /api/progress/history?jours=30 */
@RestController
@RequestMapping("/api/progress/history")
@RequiredArgsConstructor
@PreAuthorize("hasRole('CLIENT')")
public class HistoriqueController {

    private final HistoriqueService historiqueService;

    @GetMapping
    public HistoriqueDto historique(Authentication authentication,
                                    @RequestParam(defaultValue = "30") int jours) {
        return historiqueService.monHistorique(authentication, jours);
    }
}
