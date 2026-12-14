package tn.sahti.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.sahti.backend.entity.Conversation;

import java.util.List;
import java.util.Optional;

public interface ConversationRepository extends JpaRepository<Conversation, Long> {

    Optional<Conversation> findByClientIdAndProfessionnelId(Long clientId, Long professionnelId);

    List<Conversation> findAllByClientId(Long clientId);

    List<Conversation> findAllByProfessionnelId(Long professionnelId);
}
