package io.hd_backend.blogtest.user.repository;

import io.hd_backend.blogtest.user.domain.RefreshToken;
import io.hd_backend.blogtest.user.domain.RefreshTokenStatus;
import io.hd_backend.blogtest.user.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    Optional<RefreshToken> findByRefreshTokenAndStatus(String refreshToken, RefreshTokenStatus status);

    boolean existsByUserAndStatus(User user, RefreshTokenStatus status);

    List<RefreshToken> findAllByUserAndStatus(User user, RefreshTokenStatus status);

    List<RefreshToken> findAllByRefreshTokenExpiredAtBefore(LocalDateTime now);
}
