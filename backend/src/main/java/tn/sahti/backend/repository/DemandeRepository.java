package tn.sahti.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.sahti.backend.entity.Demande;
import tn.sahti.backend.entity.DemandeStatut;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface DemandeRepository extends JpaRepository<Demande, Long> {

    List<Demande> findAllByClientIdOrderByCreatedAtDesc(Long clientId);

    List<Demande> findAllByProfessionnelIdOrderByCreatedAtDesc(Long professionnelId);

    Optional<Demande> findByIdAndClientId(Long id, Long clientId);

    Optional<Demande> findByIdAndProfessionnelId(Long id, Long professionnelId);

    boolean existsByClientIdAndProfessionnelIdAndStatutIn(Long clientId, Long professionnelId,
                                                          Collection<DemandeStatut> statuts);

    boolean existsByClientIdAndProfessionnelIdAndStatut(Long clientId, Long professionnelId, DemandeStatut statut);

    List<Demande> findAllByProfessionnelIdAndStatutOrderByCreatedAtDesc(Long professionnelId, DemandeStatut statut);
}
