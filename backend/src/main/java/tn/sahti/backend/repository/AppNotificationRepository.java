package tn.sahti.backend.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.sahti.backend.entity.AppNotification;
import tn.sahti.backend.entity.User;
import java.util.List;
public interface AppNotificationRepository extends JpaRepository<AppNotification,Long> {
    List<AppNotification> findAllByUserOrderByCreatedAtDesc(User user);
}
