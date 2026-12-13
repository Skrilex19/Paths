package repository;


import model.Report;
import model.User;
import model.Vote;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VoteRepository extends JpaRepository<Vote, Long>{
    void deleteByReportId(Long reportId);

    boolean existsByUserAndReport(User user, Report report);

    int countByReportAndIsConfirmedTrue(Report report);

    int countByReportAndIsConfirmedFalse(Report report);

    List<Vote> findTop3ByReportOrderByCreatedAtDesc(Report report);

    Optional<Vote> findByUserAndReport(User user, Report report);

    void deleteByUser(User user);

}

