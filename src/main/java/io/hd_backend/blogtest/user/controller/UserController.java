package io.hd_backend.blogtest.user.controller;

import io.hd_backend.blogtest.common.constant.SuccessCode;
import io.hd_backend.blogtest.common.dto.ApiResponse;
import io.hd_backend.blogtest.user.dto.*;
import io.hd_backend.blogtest.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;

    @PostMapping({"/signup"})
    public ApiResponse<UserResponse> signup(@Valid @RequestBody UseCreateRequest request) {
        return ApiResponse.ok(
                userService.createUser(request),
                SuccessCode.USER_CREATED.getSuccessMessage()
        );
    }

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.ok(
                userService.login(request),
                SuccessCode.USER_LOGIN.getSuccessMessage()
        );
    }

    @PostMapping("/refresh")
    public ApiResponse<RefreshTokenRotation> refreshToken(
            @Valid @RequestBody RefreshTokenRequest request
    ) {
        return ApiResponse.ok(
                userService.refreshToken(request),
                null
        );
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(
            Principal principal
    ) {
        if (principal == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "인증이 필요합니다.");
        }

        userService.logout(principal.getName());

        return ApiResponse.ok(
                null,
                SuccessCode.USER_LOGOUT.getSuccessMessage()
        );
    }

}
