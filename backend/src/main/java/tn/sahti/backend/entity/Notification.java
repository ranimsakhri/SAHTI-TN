package tn.sahti.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /** ABONNEMENT, MESSAGE, RENDEZ_VOUS, PLAN_ALIMENTAIRE, PROGRAMME_SPORTIF… */
    @Column(nullable = false, length = 30)
    private String type;

    @Column(nullable = false, length = 150)
    private String titre;

    @Column(length = 500)
    private String message;

    @Column(nullable = false)
    @Builder.Default
    private Boolean lue = false;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}
