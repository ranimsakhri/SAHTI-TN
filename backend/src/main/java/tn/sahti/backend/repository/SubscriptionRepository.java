package tn.sahti.backend.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.sahti.backend.entity.Subscription;
import tn.sahti.backend.entity.User;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
public interface SubscriptionRepository extends JpaRepository<Subscription,Long> {
    Optional<Subscription> findFirstByUserAndStatusAndEndDateGreaterThanEqualOrderByEndDateDesc(User user,String status,LocalDate date);
    List<Subscription> findAllByUserAndStatusAndEndDateGreaterThanEqual(User user,String status,LocalDate date);
    List<Subscription> findAllByUserOrderByStartDateDesc(User user);
    Optional<Subscription> findByPaymentReference(String paymentReference);
}
