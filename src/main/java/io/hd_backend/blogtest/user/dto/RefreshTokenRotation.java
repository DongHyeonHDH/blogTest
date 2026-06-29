package io.hd_backend.blogtest.user.dto;

public record RefreshTokenRotation(
        String accessToken,
        String refreshToken,
        long accessExpiresInSeconds) {
}
