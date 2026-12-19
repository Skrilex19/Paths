package repository;

import model.ForumThread;
import model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ForumThreadRepository extends JpaRepository<ForumThread, Long> {
    List<ForumThread> findAllByOrderByCreatedAtDesc();

    List<ForumThread> findByReportIdOrderByCreatedAtDesc(Long reportId);

    List<ForumThread> findByUser(User user);

}
