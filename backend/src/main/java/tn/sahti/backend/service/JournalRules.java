package tn.sahti.backend.service;

import org.springframework.http.HttpStatus;
import tn.sahti.backend.exception.ApiException;

import java.time.LocalDate;
import java.time.ZoneId;

/**
 * Règles du journal : seules les données du jour courant peuvent être ajoutées ou supprimées.
 * Les jours passés restent consultables mais sont en lecture seule.
 */
public final class JournalRules {

    public static final ZoneId FUSEAU = ZoneId.of("Africa/Tunis");

    private JournalRules() {
    }

    public static LocalDate aujourdhui() {
        return LocalDate.now(FUSEAU);
    }

    public static boolean estModifiable(LocalDate date) {
        return aujourdhui().equals(date);
    }

    public static void exigerAujourdhui(LocalDate date) {
        if (date == null || estModifiable(date)) {
            return;
        }
        if (date.isAfter(aujourdhui())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "FUTURE_DAY",
                    "Vous ne pouvez pas enregistrer de données pour une date future.");
        }
        throw new ApiException(HttpStatus.FORBIDDEN, "DAY_LOCKED",
                "Les repas et activités d'un jour passé ne peuvent plus être modifiés.");
    }
}
