package io.hd_backend.blogtest.user.dto;

public record LoginResponse(
        String accessToken,
        String refreshToken,
        long accessExpiresInSeconds,
        String nickname) {
}
