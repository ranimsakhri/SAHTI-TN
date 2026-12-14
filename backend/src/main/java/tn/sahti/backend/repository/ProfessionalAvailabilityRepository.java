package tn.sahti.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.sahti.backend.entity.ProfessionalAvailability;
import tn.sahti.backend.entity.User;
import java.util.List;

public interface ProfessionalAvailabilityRepository extends JpaRepository<ProfessionalAvailability, Long> {
    List<ProfessionalAvailability> findAllByProfessionalOrderByWeekdayAscStartsAtAsc(User professional);
    void deleteAllByProfessional(User professional);
}
