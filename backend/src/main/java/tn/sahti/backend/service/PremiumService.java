package tn.sahti.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import tn.sahti.backend.entity.StatutAbonnement;
import tn.sahti.backend.entity.User;
import tn.sahti.backend.exception.ApiException;
import tn.sahti.backend.repository.AbonnementRepository;

import java.time.LocalDate;

/** Règle d'accès Premium : abonnement ACTIF et non expiré. */
@Service
@RequiredArgsConstructor
public class PremiumService {

    private final AbonnementRepository abonnementRepository;

    public boolean estPremium(User user) {
        return abonnementRepository
                .findFirstByUser_IdAndStatutOrderByDateFinDesc(user.getId(), StatutAbonnement.ACTIF)
                .filter(a -> !a.getDateFin().isBefore(LocalDate.now()))
                .isPresent();
    }

    public void exigerPremium(User user) {
        if (!estPremium(user)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "PREMIUM_REQUIRED",
                    "Cette fonctionnalité est réservée aux abonnés Premium.");
        }
    }
}
