package tn.sahti.backend.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record PlanDto(
        Long id,
        String type,
        String titre,
        String auteurNom,
        String conseils,
        LocalDate dateDebut,
        LocalDate dateFin,
        List<Ligne> lignes,
        LocalDateTime dateCreation
) {
    public record Ligne(String jour, String titre, String detail) {
    }
}
