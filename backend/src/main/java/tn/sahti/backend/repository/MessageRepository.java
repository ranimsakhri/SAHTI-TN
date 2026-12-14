package tn.sahti.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.sahti.backend.entity.Message;

import java.util.List;
import java.util.Optional;

public interface MessageRepository extends JpaRepository<Message, Long> {

    List<Message> findAllByConversationIdOrderByDateEnvoiAscIdAsc(Long conversationId);

    Optional<Message> findFirstByConversationIdOrderByDateEnvoiDescIdDesc(Long conversationId);

    /** Messages reçus (envoyés par l'autre participant) et pas encore lus. */
    List<Message> findAllByConversationIdAndExpediteurIdNotAndLuFalse(Long conversationId, Long expediteurId);

    long countByConversationIdAndExpediteurIdNotAndLuFalse(Long conversationId, Long expediteurId);
}
