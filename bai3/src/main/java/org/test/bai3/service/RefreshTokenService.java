package org.test.bai3.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.test.bai3.modal.RefreshToken;
import org.test.bai3.modal.User;
import org.test.bai3.repository.RefreshTokenRepository;
import org.test.bai3.repository.UserRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;

    private final long refreshTokenDurationMs = 7 * 24 * 60 * 60 * 1000;

    public RefreshToken createRefreshToken(Long userId, String deviceId) {
        User user = userRepository.findById(userId).orElseThrow();
        RefreshToken token =
                RefreshToken.builder()
                        .token(UUID.randomUUID().toString())
                        .deviceId(deviceId)
                        .expiryDate(
                                Instant.now().plusMillis(
                                        refreshTokenDurationMs
                                )
                        )
                        .user(user)
                        .build();

        return refreshTokenRepository.save(token);
    }

    public RefreshToken verifyExpiration(
            RefreshToken token
    ) {

        if (token.getExpiryDate()
                .isBefore(Instant.now())) {

            refreshTokenRepository.delete(token);

            throw new RuntimeException(
                    "Refresh token expired"
            );
        }

        return token;
    }

    @Transactional
    public void logoutCurrentDevice(
            Long userId,
            String deviceId
    ) {

        refreshTokenRepository
                .deleteByUserIdAndDeviceId(
                        userId,
                        deviceId
                );
    }

    @Transactional
    public void logoutAllDevices(
            Long userId
    ) {

        refreshTokenRepository
                .deleteByUserId(userId);
    }

    public void cleanupExpiredTokens() {

        List<RefreshToken> expiredTokens =
                refreshTokenRepository
                        .findByExpiryDateBefore(
                                Instant.now()
                        );

        refreshTokenRepository.deleteAll(
                expiredTokens
        );
    }
}
