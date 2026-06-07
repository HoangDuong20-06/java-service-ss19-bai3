package org.test.bai3.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.test.bai3.modal.RefreshToken;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface RefreshTokenRepository
        extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByToken(
            String token
    );

    void deleteByToken(
            String token
    );

    void deleteByUserId(
            Long userId
    );

    void deleteByUserIdAndDeviceId(
            Long userId,
            String deviceId
    );

    List<RefreshToken> findByExpiryDateBefore(
            Instant time
    );
}
