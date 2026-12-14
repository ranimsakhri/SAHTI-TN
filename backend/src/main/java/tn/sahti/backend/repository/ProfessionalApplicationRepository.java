package tn.sahti.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.sahti.backend.entity.ApplicationStatus;
import tn.sahti.backend.entity.ProfessionalApplication;
import tn.sahti.backend.entity.User;
import tn.sahti.backend.entity.UserStatus;

import java.util.List;
import java.util.Optional;

public interface ProfessionalApplicationRepository extends JpaRepository<ProfessionalApplication, Long> {
    Optional<ProfessionalApplication> findByUser(User user);
    List<ProfessionalApplication> findAllByOrderBySubmittedAtDesc();
    List<ProfessionalApplication> findByStatusOrderBySubmittedAtDesc(ApplicationStatus status);

    @Query("""
            select a from ProfessionalApplication a join fetch a.user u
            where a.status = :appStatus and u.status = :userStatus
            order by u.prenom, u.nom
            """)
    List<ProfessionalApplication> findByStatuses(@Param("appStatus") ApplicationStatus appStatus,
                                                 @Param("userStatus") UserStatus userStatus);

    @Query("""
            select a from ProfessionalApplication a join fetch a.user u
            where u.id = :userId and a.status = :appStatus and u.status = :userStatus
            """)
    Optional<ProfessionalApplication> findValideeByUserId(@Param("userId") Long userId,
                                                          @Param("appStatus") ApplicationStatus appStatus,
                                                          @Param("userStatus") UserStatus userStatus);

    /** Professionnels visibles des clients : dossier approuvé par l'admin ET compte actif. */
    default List<ProfessionalApplication> findValidees() {
        return findByStatuses(ApplicationStatus.APPROUVE, UserStatus.ACTIF);
    }

    default Optional<ProfessionalApplication> findValidee(Long userId) {
        return findValideeByUserId(userId, ApplicationStatus.APPROUVE, UserStatus.ACTIF);
    }
}
