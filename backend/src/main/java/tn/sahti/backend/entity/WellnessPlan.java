package tn.sahti.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity @Table(name="wellness_plans") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class WellnessPlan {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="client_id", nullable=false) private User client;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="professional_id") private User professional;
    @Column(name="plan_type",nullable=false, length=16) private String type;
    @Column(nullable=false, length=120) private String title;
    @Column(nullable=false, columnDefinition="TEXT") private String details;
    @Column(nullable=false) private LocalDate startsOn;
    @Column(nullable=false) private LocalDate endsOn;
    @Column(nullable=false) private LocalDateTime createdAt;
}
