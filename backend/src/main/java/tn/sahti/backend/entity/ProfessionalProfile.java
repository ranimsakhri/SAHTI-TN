package tn.sahti.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * Informations publiques complémentaires d'un professionnel (ville, tarif, expérience, note).
 * La spécialité et la présentation restent dans {@link ProfessionalApplication} (dossier validé par l'admin).
 */
@Entity
@Table(name = "professional_profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProfessionalProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(length = 100)
    private String ville;

    @Column(precision = 8, scale = 2)
    private BigDecimal tarifConsultation;

    private Integer anneesExperience;

    private Double noteMoyenne;
}
