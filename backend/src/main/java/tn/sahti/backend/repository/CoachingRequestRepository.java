package tn.sahti.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.sahti.backend.entity.CoachingRequest;
import tn.sahti.backend.entity.Role;
import tn.sahti.backend.entity.User;
import tn.sahti.backend.entity.CoachingRequestStatus;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CoachingRequestRepository extends JpaRepository<CoachingRequest, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from CoachingRequest r where r.id = :id")
    Optional<CoachingRequest> findByIdForUpdate(@Param("id") Long id);
    List<CoachingRequest> findAllByProfessionalTypeOrderByCreatedAtDesc(Role professionalType);
    List<CoachingRequest> findAllByClientOrderByCreatedAtDesc(User client);
    @Query("select distinct r.client.id from CoachingRequest r where r.status = :status")
    Set<Long> findClientIdsWithAcceptedRequest(@Param("status") CoachingRequestStatus status);
    boolean existsByClientAndStatus(User client, CoachingRequestStatus status);
    boolean existsByClientAndProfessionalAndProfessionalTypeAndStatusAndConsentGivenTrue(User client, User professional,
                                                                                         Role professionalType, CoachingRequestStatus status);
}
