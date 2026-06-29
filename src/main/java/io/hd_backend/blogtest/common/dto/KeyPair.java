package io.hd_backend.blogtest.common.dto;

public record KeyPair(
        String accessToken,
        String refreshToken
) {
}
