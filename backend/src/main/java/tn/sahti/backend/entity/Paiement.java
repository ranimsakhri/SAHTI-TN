
package tn.sahti.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "paiements")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Paiement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "abonnement_id", nullable = false)
    private Abonnement abonnement;

    @Column(nullable = false, unique = true, length = 36)
    private String reference;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal montant;

    @Column(nullable = false, length = 3)
    @Builder.Default
    private String devise = "TND";

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutPaiement statut;

    @Column(length = 30)
    @Builder.Default
    private String methode = "CARTE_SIMULEE";

    @Column(length = 4)
    private String quatreDerniersChiffres;

    @Column(nullable = false, updatable = false)
    private LocalDateTime datePaiement;

    @PrePersist
    protected void onCreate() {
        if (this.reference == null) {
            this.reference = UUID.randomUUID().toString();
        }

        if (this.datePaiement == null) {
            this.datePaiement = LocalDateTime.now();
        }

        if (this.statut == null) {
            this.statut = StatutPaiement.EN_ATTENTE;
        }
    }
}
