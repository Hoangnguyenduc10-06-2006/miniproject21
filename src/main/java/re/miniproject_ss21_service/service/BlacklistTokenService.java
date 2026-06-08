package re.miniproject_ss21_service.service;

import re.miniproject_ss21_service.model.BlacklistToken;
import re.miniproject_ss21_service.repository.BlacklistTokenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Date;

@Service
public class BlacklistTokenService {

    @Autowired
    private BlacklistTokenRepository blacklistTokenRepository;

    @Transactional
    public void blacklistToken(String token, Date expirationDate, Long userId) {
        BlacklistToken blacklistToken = new BlacklistToken();
        blacklistToken.setToken(token);
        blacklistToken.setExpiredAt(convertToLocalDateTime(expirationDate));
        blacklistToken.setUserId(userId);
        blacklistTokenRepository.save(blacklistToken);
    }

    public boolean isTokenBlacklisted(String token) {
        return blacklistTokenRepository.findByToken(token).isPresent();
    }

    @Transactional
    public void cleanupExpiredTokens() {
        blacklistTokenRepository.deleteByExpiredAtBefore(LocalDateTime.now());
    }

    @Transactional
    public void deleteByUserId(Long userId) {
        blacklistTokenRepository.deleteByUserId(userId);
    }

    private LocalDateTime convertToLocalDateTime(Date date) {
        return new java.sql.Timestamp(date.getTime()).toLocalDateTime();
    }
}
