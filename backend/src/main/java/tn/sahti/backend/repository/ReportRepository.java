package tn.sahti.backend.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.sahti.backend.entity.Report;
import java.util.List;
public interface ReportRepository extends JpaRepository<Report,Long> {
    List<Report> findAllByOrderByCreatedAtDesc();
    List<Report> findAllByReporterOrderByCreatedAtDesc(tn.sahti.backend.entity.User reporter);
    long countByStatus(String status);
}
