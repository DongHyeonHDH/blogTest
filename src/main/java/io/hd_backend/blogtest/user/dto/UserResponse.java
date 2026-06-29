package io.hd_backend.blogtest.user.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.hd_backend.blogtest.user.domain.User;

import java.time.LocalDateTime;

public record UserResponse(
        @JsonProperty("userId")
        Long id,
        String email,
        String nickname,
        LocalDateTime createdAt,
        LocalDateTime lastLoginAt
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getNickname(),
                user.getCreatedAt(),
                user.getLastLoginAt()
        );
    }
}
