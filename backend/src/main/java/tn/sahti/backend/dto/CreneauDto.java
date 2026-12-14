package tn.sahti.backend.dto;

import tn.sahti.backend.entity.Creneau;

import java.time.LocalDate;
import java.time.LocalTime;

public record CreneauDto(
        Long id,
        LocalDate date,
        LocalTime heureDebut,
        LocalTime heureFin,
        boolean disponible
) {
    public static CreneauDto from(Creneau c) {
        return new CreneauDto(c.getId(), c.getDate(), c.getHeureDebut(), c.getHeureFin(),
                Boolean.TRUE.equals(c.getDisponible()));
    }
}
