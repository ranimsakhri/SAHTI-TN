package tn.sahti.backend.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.sahti.backend.entity.DemoPayment;
import java.util.Optional;
public interface DemoPaymentRepository extends JpaRepository<DemoPayment,Long> { Optional<DemoPayment> findByReference(String reference); }
