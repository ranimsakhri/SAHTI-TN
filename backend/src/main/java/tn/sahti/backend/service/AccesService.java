package tn.sahti.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import tn.sahti.backend.entity.Role;
import tn.sahti.backend.entity.User;
import tn.sahti.backend.exception.ApiException;
import tn.sahti.backend.repository.UserRepository;

/** Résolution de l'utilisateur connecté et contrôles d'accès communs à l'espace accompagnement. */
@Service
@RequiredArgsConstructor
public class AccesService {

    private final UserRepository userRepository;
    private final PremiumService premiumService;

    public User utilisateur(Authentication authentication) {
        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "Compte introuvable"));
    }

    /** Client connecté (sans condition d'abonnement). */
    public User client(Authentication authentication) {
        User user = utilisateur(authentication);
        if (user.getRole() != Role.CLIENT) {
            throw new ApiException(HttpStatus.FORBIDDEN, "CLIENT_ONLY",
                    "Cette fonctionnalité est réservée aux clients.");
        }
        return user;
    }

    /** Client connecté disposant d'un abonnement Premium actif, sinon 403 PREMIUM_REQUIRED. */
    public User clientPremium(Authentication authentication) {
        User user = client(authentication);
        premiumService.exigerPremium(user);
        return user;
    }

    /** Nutritionniste ou coach connecté. */
    public User professionnel(Authentication authentication) {
        User user = utilisateur(authentication);
        if (!estProfessionnel(user)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "PRO_ONLY",
                    "Cette fonctionnalité est réservée aux professionnels.");
        }
        return user;
    }

    public static boolean estProfessionnel(User user) {
        return user.getRole() == Role.NUTRITIONNISTE || user.getRole() == Role.COACH;
    }

    public static String nomComplet(User user) {
        return user.getPrenom() + " " + user.getNom();
    }
}
