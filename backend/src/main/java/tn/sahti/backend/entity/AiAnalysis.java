package tn.sahti.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Résultat d'une analyse de plat par IA. L'image n'est pas conservée (collecte minimale) :
 * seuls les aliments estimés et les calories le sont, pour traçabilité et limite journalière.
 */
@Entity
@Table(name = "ai_analyses")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AiAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(length = 120)
    private String dishName;

    @Column(columnDefinition = "TEXT")
    private String itemsJson;

    @Column(precision = 8, scale = 1)
    private BigDecimal totalCalories;

    private Double confidence;

    /** IA (service d'analyse d'image) ou DEMO (aucune clé configurée). */
    @Column(length = 10)
    private String mode;

    @Column(nullable = false)
    @Builder.Default
    private Boolean validated = false;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}
