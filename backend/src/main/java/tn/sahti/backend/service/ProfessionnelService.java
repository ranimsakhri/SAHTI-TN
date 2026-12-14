package tn.sahti.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.sahti.backend.dto.CreneauDto;
import tn.sahti.backend.dto.ProfessionnelDto;
import tn.sahti.backend.entity.ProfessionalApplication;
import tn.sahti.backend.entity.ProfessionalProfile;
import tn.sahti.backend.entity.Role;
import tn.sahti.backend.exception.ApiException;
import tn.sahti.backend.repository.CreneauRepository;
import tn.sahti.backend.repository.ProfessionalApplicationRepository;
import tn.sahti.backend.repository.ProfessionalProfileRepository;

import java.text.Normalizer;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * BF15 : recherche et consultation des professionnels.
 * Seuls les professionnels dont le dossier a été approuvé par l'administrateur (compte ACTIF) sont visibles.
 */
@Service
@RequiredArgsConstructor
public class ProfessionnelService {

    private final ProfessionalApplicationRepository applicationRepository;
    private final ProfessionalProfileRepository profileRepository;
    private final CreneauRepository creneauRepository;
    private final AccesService acces;

    @Transactional(readOnly = true)
    public List<ProfessionnelDto> rechercher(Authentication authentication, String type, String q) {
        acces.clientPremium(authentication);

        Role role = lireType(type);
        String recherche = normaliser(q);

        List<ProfessionalApplication> validees = applicationRepository.findValidees().stream()
                .filter(a -> role == null || a.getType() == role)
                .toList();

        Map<Long, ProfessionalProfile> profils = profileRepository
                .findAllByUserIdIn(validees.stream().map(a -> a.getUser().getId()).toList())
                .stream()
                .collect(Collectors.toMap(p -> p.getUser().getId(), Function.identity()));

        return validees.stream()
                .map(a -> ProfessionnelDto.of(a, profils.get(a.getUser().getId())))
                .filter(dto -> recherche.isEmpty() || correspond(dto, recherche))
                .toList();
    }

    @Transactional(readOnly = true)
    public ProfessionnelDto detail(Authentication authentication, Long id) {
        acces.clientPremium(authentication);
        ProfessionalApplication application = valide(id);
        ProfessionalProfile profil = profileRepository.findByUserId(id).orElse(null);
        return ProfessionnelDto.of(application, profil);
    }

    /** Créneaux libres et à venir d'un professionnel validé. */
    @Transactional(readOnly = true)
    public List<CreneauDto> creneaux(Authentication authentication, Long id) {
        acces.clientPremium(authentication);
        valide(id);

        LocalDateTime maintenant = LocalDateTime.now(JournalRules.FUSEAU);
        return creneauRepository
                .findAllByProfessionnelIdAndDisponibleTrueAndDateGreaterThanEqualOrderByDateAscHeureDebutAsc(
                        id, maintenant.toLocalDate())
                .stream()
                .filter(c -> LocalDateTime.of(c.getDate(), c.getHeureDebut()).isAfter(maintenant))
                .map(CreneauDto::from)
                .toList();
    }

    /** Dossier approuvé + compte actif, sinon 404 (un professionnel non validé reste invisible). */
    public ProfessionalApplication valide(Long id) {
        return applicationRepository.findValidee(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PRO_NOT_FOUND",
                        "Professionnel introuvable ou non validé."));
    }

    private Role lireType(String type) {
        if (type == null || type.isBlank()) {
            return null;
        }
        try {
            Role role = Role.valueOf(type.trim().toUpperCase(Locale.ROOT));
            if (role == Role.NUTRITIONNISTE || role == Role.COACH) {
                return role;
            }
        } catch (IllegalArgumentException ignored) {
            // traité ci-dessous
        }
        throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_TYPE",
                "Type de professionnel invalide (NUTRITIONNISTE ou COACH).");
    }

    private boolean correspond(ProfessionnelDto dto, String recherche) {
        String texte = normaliser(String.join(" ",
                nullSafe(dto.prenom()), nullSafe(dto.nom()), nullSafe(dto.specialites()), nullSafe(dto.ville())));
        return texte.contains(recherche);
    }

    private static String nullSafe(String s) {
        return s == null ? "" : s;
    }

    /** Minuscules, sans accents : « Tunis » trouve « tunis », « Éléna » trouve « elena ». */
    static String normaliser(String s) {
        if (s == null) {
            return "";
        }
        String sansAccents = Normalizer.normalize(s.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return sansAccents.toLowerCase(Locale.ROOT);
    }
}
