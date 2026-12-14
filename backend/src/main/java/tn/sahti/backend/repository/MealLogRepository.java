package tn.sahti.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.sahti.backend.entity.MealLog;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface MealLogRepository extends JpaRepository<MealLog, Long> {
    List<MealLog> findAllByUserIdAndDateOrderByIdAsc(Long userId, LocalDate date);
    Optional<MealLog> findByIdAndUserId(Long id, Long userId);

    List<MealLog> findAllByUserIdAndDateBetweenOrderByDateAscIdAsc(Long userId, LocalDate from, LocalDate to);
}
