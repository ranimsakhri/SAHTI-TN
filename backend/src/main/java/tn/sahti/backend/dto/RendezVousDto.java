package tn.sahti.backend.dto;

import tn.sahti.backend.entity.RendezVous;

import java.time.LocalDate;
import java.time.LocalTime;

public record RendezVousDto(
        Long id,
        Long professionnelId,
        String professionnelNom,
        String professionnelType,
        Long clientId,
        String clientNom,
        LocalDate date,
        LocalTime heureDebut,
        LocalTime heureFin,
        String statut,
        String motif
) {
    public static RendezVousDto from(RendezVous r) {
        var pro = r.getProfessionnel();
        var client = r.getClient();
        var c = r.getCreneau();
        return new RendezVousDto(
                r.getId(),
                pro.getId(),
                pro.getPrenom() + " " + pro.getNom(),
                pro.getRole().name(),
                client.getId(),
                client.getPrenom() + " " + client.getNom(),
                c.getDate(),
                c.getHeureDebut(),
                c.getHeureFin(),
                r.getStatut().name(),
                r.getMotif()
        );
    }
}
