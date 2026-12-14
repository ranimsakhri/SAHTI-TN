
package tn.sahti.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.sahti.backend.entity.Abonnement;
import tn.sahti.backend.entity.StatutAbonnement;

import java.util.List;
import java.util.Optional;

public interface AbonnementRepository
        extends JpaRepository<Abonnement, Long> {

    // Tous les abonnements d'un utilisateur
    List<Abonnement> findByUser_IdOrderByDateDebutDesc(Long userId);

    // Dernier abonnement actif d'un utilisateur
    Optional<Abonnement> findFirstByUser_IdAndStatutOrderByDateFinDesc(
            Long userId,
            StatutAbonnement statut
    );

    // Vérifier si l'utilisateur possède un abonnement actif
    boolean existsByUser_IdAndStatut(
            Long userId,
            StatutAbonnement statut
    );
}
