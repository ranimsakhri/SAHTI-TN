package tn.sahti.backend.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.sahti.backend.entity.Appointment;
import tn.sahti.backend.entity.User;
import java.util.List;
import java.time.LocalDateTime;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
public interface AppointmentRepository extends JpaRepository<Appointment,Long> {
    List<Appointment> findAllByClientOrProfessionalOrderByStartsAtDesc(User client,User professional);
    @Query("select count(a) from Appointment a where a.professional = :professional and a.status not in ('REFUSE','ANNULE') and a.startsAt < :requestedEnd and a.startsAt > :requestedStartMinusDuration")
    long countOverlappingAppointments(@Param("professional") User professional, @Param("requestedEnd") LocalDateTime requestedEnd,
                                     @Param("requestedStartMinusDuration") LocalDateTime requestedStartMinusDuration);
}
