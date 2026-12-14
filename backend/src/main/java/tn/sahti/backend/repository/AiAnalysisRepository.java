package tn.sahti.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.sahti.backend.entity.AiAnalysis;

import java.time.LocalDateTime;

public interface AiAnalysisRepository extends JpaRepository<AiAnalysis, Long> {
    long countByUserIdAndCreatedAtAfter(Long userId, LocalDateTime since);
}
