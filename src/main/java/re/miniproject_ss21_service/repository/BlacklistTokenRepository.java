package re.miniproject_ss21_service.repository;

import re.miniproject_ss21_service.model.BlacklistToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BlacklistTokenRepository extends JpaRepository<BlacklistToken, Long> {
    Optional<BlacklistToken> findByToken(String token);
    void deleteByExpiredAtBefore(java.time.LocalDateTime dateTime);
    void deleteByUserId(Long userId);
}
