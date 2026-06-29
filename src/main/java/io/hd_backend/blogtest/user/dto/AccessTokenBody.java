package io.hd_backend.blogtest.user.dto;


import io.hd_backend.blogtest.user.domain.Role;
import lombok.Builder;

@Builder
public record AccessTokenBody(
        String email,
        Role role
) {
}
