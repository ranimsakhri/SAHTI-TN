package tn.sahti.backend.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.sahti.backend.entity.Creneau;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface CreneauRepository extends JpaRepository<Creneau, Long> {

    /** Créneaux libres à partir d'une date (le filtrage de l'heure est fait par le service). */
    List<Creneau> findAllByProfessionnelIdAndDisponibleTrueAndDateGreaterThanEqualOrderByDateAscHeureDebutAsc(
            Long professionnelId, LocalDate date);

    List<Creneau> findAllByProfessionnelIdAndDateGreaterThanEqualOrderByDateAscHeureDebutAsc(
            Long professionnelId, LocalDate date);

    List<Creneau> findAllByProfessionnelIdAndDate(Long professionnelId, LocalDate date);

    Optional<Creneau> findByIdAndProfessionnelId(Long id, Long professionnelId);

    /** Verrou pessimiste : évite que deux clients réservent le même créneau en même temps. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Creneau c where c.id = :id")
    Optional<Creneau> findByIdForUpdate(@Param("id") Long id);
}
