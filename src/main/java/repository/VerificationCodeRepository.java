package repository;

import model.CodeType;
import model.User;
import model.VerificationCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;


@Repository
public interface VerificationCodeRepository extends JpaRepository<VerificationCode, Long> {
    Optional<VerificationCode> findTopByUserAndTypeAndUsedFalseOrderByExpiresAtDesc(User user, CodeType type);

    void deleteByUserAndType(User user, CodeType type);
    void deleteByUser(User user);
}
