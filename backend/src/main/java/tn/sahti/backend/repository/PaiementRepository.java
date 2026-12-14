
package tn.sahti.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.sahti.backend.entity.Paiement;

import java.util.List;
import java.util.Optional;

public interface PaiementRepository
        extends JpaRepository<Paiement, Long> {
    List<Paiement> findByAbonnement_User_IdOrderByDatePaiementDesc(
            Long userId
    );
    // Historique des paiements d'un abonnement
    List<Paiement> findByAbonnement_IdOrderByDatePaiementDesc(
            Long abonnementId
    );

    // Rechercher un paiement par sa référence
    Optional<Paiement> findByReference(String reference);

    // Vérifier l'existence d'une référence
    boolean existsByReference(String reference);
}
