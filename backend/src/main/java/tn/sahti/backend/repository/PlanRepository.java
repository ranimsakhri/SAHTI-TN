package tn.sahti.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.sahti.backend.entity.Plan;
import tn.sahti.backend.entity.PlanKind;

import java.util.List;

public interface PlanRepository extends JpaRepository<Plan, Long> {
    List<Plan> findAllByClientIdAndKindOrderByCreatedAtDesc(Long clientId, PlanKind kind);
}
