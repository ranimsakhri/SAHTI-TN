package tn.sahti.backend.dto;

import tn.sahti.backend.entity.ProfessionalApplication;
import tn.sahti.backend.entity.ProfessionalProfile;

import java.math.BigDecimal;

/** Fiche publique d'un professionnel validé par l'administrateur (BF15). L'id est celui du compte utilisateur. */
public record ProfessionnelDto(
        Long id,
        String nom,
        String prenom,
        String type,
        String specialites,
        String bio,
        String ville,
        BigDecimal tarifConsultation,
        Integer anneesExperience,
        Double noteMoyenne
) {
    public static ProfessionnelDto of(ProfessionalApplication application, ProfessionalProfile profile) {
        var user = application.getUser();
        return new ProfessionnelDto(
                user.getId(),
                user.getNom(),
                user.getPrenom(),
                application.getType().name(),
                application.getSpecialite(),
                application.getBio(),
                profile == null ? null : profile.getVille(),
                profile == null ? null : profile.getTarifConsultation(),
                profile == null ? null : profile.getAnneesExperience(),
                profile == null ? null : profile.getNoteMoyenne()
        );
    }
}
