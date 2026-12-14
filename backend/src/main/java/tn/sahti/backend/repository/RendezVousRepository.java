package tn.sahti.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.sahti.backend.entity.RendezVous;
import tn.sahti.backend.entity.RendezVousStatut;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface RendezVousRepository extends JpaRepository<RendezVous, Long> {

    @Query("""
            select r from RendezVous r join fetch r.creneau c join fetch r.professionnel
            where r.client.id = :clientId
            order by c.date desc, c.heureDebut desc
            """)
    List<RendezVous> findAllByClient(@Param("clientId") Long clientId);

    @Query("""
            select r from RendezVous r join fetch r.creneau c join fetch r.client
            where r.professionnel.id = :professionnelId
            order by c.date desc, c.heureDebut desc
            """)
    List<RendezVous> findAllByProfessionnel(@Param("professionnelId") Long professionnelId);

    Optional<RendezVous> findByIdAndClientId(Long id, Long clientId);

    Optional<RendezVous> findByIdAndProfessionnelId(Long id, Long professionnelId);

    /** Rendez-vous actifs d'un client à partir d'une date (détection de chevauchement). */
    @Query("""
            select r from RendezVous r join fetch r.creneau c
            where r.client.id = :clientId and r.statut in :statuts and c.date >= :depuis
            """)
    List<RendezVous> findActifsDuClient(@Param("clientId") Long clientId,
                                        @Param("statuts") Collection<RendezVousStatut> statuts,
                                        @Param("depuis") LocalDate depuis);

    /** Rendez-vous confirmés sur une plage de dates (rappels et clôture automatique). */
    @Query("""
            select r from RendezVous r
            join fetch r.creneau c join fetch r.client join fetch r.professionnel
            where r.statut = :statut and c.date between :debut and :fin
            """)
    List<RendezVous> findByStatutEntre(@Param("statut") RendezVousStatut statut,
                                       @Param("debut") LocalDate debut,
                                       @Param("fin") LocalDate fin);

    boolean existsByClientIdAndProfessionnelIdAndStatutIn(Long clientId, Long professionnelId,
                                                          Collection<RendezVousStatut> statuts);
}
