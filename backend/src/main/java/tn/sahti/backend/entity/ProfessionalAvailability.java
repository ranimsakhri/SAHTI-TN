package tn.sahti.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalTime;

@Entity
@Table(name = "professional_availability")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ProfessionalAvailability {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "professional_id", nullable = false)
    private User professional;
    @Column(nullable = false)
    private int weekday;
    @Column(nullable = false)
    private LocalTime startsAt;
    @Column(nullable = false)
    private LocalTime endsAt;
}
