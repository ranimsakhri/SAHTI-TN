package tn.sahti.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity @Table(name="appointments") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Appointment {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="client_id", nullable=false) private User client;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="professional_id", nullable=false) private User professional;
    @Column(nullable=false) private LocalDateTime startsAt;
    @Column(nullable=false, length=16) private String status;
    @Column(nullable=false, length=16) private String mode;
    @Column(length=500) private String note;
}
