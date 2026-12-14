package tn.sahti.backend.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.sahti.backend.entity.WellnessPlan;
import tn.sahti.backend.entity.User;
import java.util.List;
public interface WellnessPlanRepository extends JpaRepository<WellnessPlan,Long> {
    List<WellnessPlan> findAllByClientOrderByCreatedAtDesc(User client);
    List<WellnessPlan> findAllByProfessionalOrderByCreatedAtDesc(User professional);
}
