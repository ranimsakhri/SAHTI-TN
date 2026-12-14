package tn.sahti.backend.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.sahti.backend.entity.DirectMessage;
import tn.sahti.backend.entity.User;
import java.util.List;
public interface DirectMessageRepository extends JpaRepository<DirectMessage,Long> {
    List<DirectMessage> findAllBySenderAndReceiverOrSenderAndReceiverOrderBySentAtAsc(User a,User b,User c,User d);
    long countByReceiverAndReadAtIsNull(User receiver);
    List<DirectMessage> findAllByReceiverAndReadAtIsNull(User receiver);
}
