package tn.sahti.backend.dto;

import java.time.LocalDate;
import java.util.List;

/** Historique avancé et progression d'un client sur une période (BF Premium). */
public record HistoriqueDto(
        LocalDate dateDebut,
        LocalDate dateFin,
        int nbJours,
        int joursAvecDonnees,
        double moyenneCaloriesConsommees,
        double moyenneCaloriesDepensees,
        double moyenneBilan,
        int totalRepas,
        int totalActivites,
        int totalMinutesActives,
        double totalCaloriesDepensees,
        Double poids,
        String objectif,
        List<Jour> jours
) {
    public record Jour(
            LocalDate date,
            double caloriesConsommees,
            int caloriesDepensees,
            double bilan,
            int nbRepas,
            int nbActivites,
            int minutesActives
    ) {
    }
}
