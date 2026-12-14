package tn.sahti.backend.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tn.sahti.backend.dto.CreneauDto;
import tn.sahti.backend.dto.ProfessionnelDto;
import tn.sahti.backend.service.ProfessionnelService;

import java.util.List;

/** BF15 : liste des professionnels validés par l'admin (client Premium). */
@RestController
@RequestMapping("/api/professionnels")
@RequiredArgsConstructor
@PreAuthorize("hasRole('CLIENT')")
public class ProfessionnelController {

    private final ProfessionnelService professionnelService;

    @GetMapping
    public List<ProfessionnelDto> rechercher(Authentication authentication,
                                             @RequestParam(required = false) String type,
                                             @RequestParam(required = false) String q) {
        return professionnelService.rechercher(authentication, type, q);
    }

    @GetMapping("/{id}")
    public ProfessionnelDto detail(Authentication authentication, @PathVariable Long id) {
        return professionnelService.detail(authentication, id);
    }

    @GetMapping("/{id}/creneaux")
    public List<CreneauDto> creneaux(Authentication authentication, @PathVariable Long id) {
        return professionnelService.creneaux(authentication, id);
    }
}
