package repository;

import model.ForumMessage;
import model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ForumMessageRepository extends JpaRepository<ForumMessage, Long> {

    List<ForumMessage> findByThreadIdOrderByCreatedAtAsc(Long threadId);

    int countByThreadId(Long threadId);
    void deleteByThreadId(Long threadId);
    void deleteByUser(User user);

}
