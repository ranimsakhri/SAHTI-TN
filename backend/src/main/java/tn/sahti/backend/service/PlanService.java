package tn.sahti.backend.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tn.sahti.backend.dto.CreatePlanRequest;
import tn.sahti.backend.dto.PlanDto;
import tn.sahti.backend.entity.Plan;
import tn.sahti.backend.entity.PlanKind;
import tn.sahti.backend.entity.Role;
import tn.sahti.backend.entity.User;
import tn.sahti.backend.repository.PlanRepository;
import tn.sahti.backend.repository.UserRepository;

import java.util.List;

/** Plans alimentaires (BF19) et programmes sportifs (BF20). */
@Service
@RequiredArgsConstructor
public class PlanService {

    private final PlanRepository planRepository;
    private final UserRepository userRepository;
    private final PremiumService premiumService;
    private final NotificationService notificationService;
    private final ObjectMapper mapper = new ObjectMapper();

    // Côté client : consultation de ses plans (Premium)
    @Transactional(readOnly = true)
    public List<PlanDto> mesPlans(Authentication authentication, PlanKind kind) {
        User client = current(authentication);
        premiumService.exigerPremium(client);
        return planRepository.findAllByClientIdAndKindOrderByCreatedAtDesc(client.getId(), kind)
                .stream().map(this::toDto).toList();
    }

    // Côté professionnel : création / envoi d'un plan à un client
    @Transactional
    public PlanDto creer(Authentication authentication, PlanKind kind, CreatePlanRequest request) {
        User auteur = current(authentication);
        Role attendu = kind == PlanKind.NUTRITION ? Role.NUTRITIONNISTE : Role.COACH;
        if (auteur.getRole() != attendu) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Action réservée au rôle " + attendu);
        }
        User client = userRepository.findById(request.clientId())
                .filter(u -> u.getRole() == Role.CLIENT)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Client introuvable"));

        Plan plan = planRepository.save(Plan.builder()
                .client(client).author(auteur).kind(kind)
                .titre(request.titre().trim())
                .conseils(request.conseils())
                .dateDebut(request.dateDebut()).dateFin(request.dateFin())
                .lignesJson(ecrire(request.lignes()))
                .build());

        notificationService.notifier(client,
                kind == PlanKind.NUTRITION ? "PLAN_ALIMENTAIRE" : "PROGRAMME_SPORTIF",
                kind == PlanKind.NUTRITION ? "Nouveau plan alimentaire" : "Nouveau programme sportif",
                auteur.getPrenom() + " " + auteur.getNom() + " vous a envoyé : " + plan.getTitre());
        return toDto(plan);
    }

    private PlanDto toDto(Plan p) {
        List<PlanDto.Ligne> lignes;
        try {
            lignes = mapper.readValue(p.getLignesJson(), new TypeReference<List<PlanDto.Ligne>>() {});
        } catch (Exception e) {
            lignes = List.of();
        }
        return new PlanDto(p.getId(), p.getKind().name(), p.getTitre(),
                p.getAuthor().getPrenom() + " " + p.getAuthor().getNom(),
                p.getConseils(), p.getDateDebut(), p.getDateFin(), lignes, p.getCreatedAt());
    }

    private String ecrire(Object o) {
        try {
            return mapper.writeValueAsString(o);
        } catch (Exception e) {
            return "[]";
        }
    }

    private User current(Authentication authentication) {
        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Compte introuvable"));
    }
}
