package io.hd_backend.blogtest.user.service;

import io.hd_backend.blogtest.common.constant.ErrorCode;
import io.hd_backend.blogtest.common.dto.KeyPair;
import io.hd_backend.blogtest.common.exception.BusinessException;
import io.hd_backend.blogtest.user.domain.RefreshToken;
import io.hd_backend.blogtest.user.domain.RefreshTokenStatus;
import io.hd_backend.blogtest.user.domain.Role;
import io.hd_backend.blogtest.user.domain.User;
import io.hd_backend.blogtest.user.dto.*;
import io.hd_backend.blogtest.user.repository.RefreshTokenRepository;
import io.hd_backend.blogtest.user.repository.UserRepository;
import io.jsonwebtoken.JwtException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final JwtProvider jwtProvider;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserResponse createUser(UseCreateRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new BusinessException(ErrorCode.UNVALID_EMAIL_ADDRESS);
        }

        User user = User.builder()
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .nickname(request.nickname())
                .role(Role.USER)
                .build();

        User savedUser = userRepository.save(user);
        return UserResponse.from(savedUser);
    }

    @Transactional
    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.INVALID_LOGIN_INFORMATION
                ));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new BusinessException(
                    ErrorCode.INVALID_LOGIN_INFORMATION
            );
        }

        user.recordLogin();
        KeyPair keyPair = jwtProvider.createTokenPair(
                new AccessTokenBody(user.getEmail(), user.getRole())
        );

        refreshTokenRepository.save(RefreshToken.builder()
                .refreshToken(keyPair.refreshToken())
                .refreshTokenExpiredAt(LocalDateTime.now().plusSeconds(
                        jwtProvider.getRefreshTokenExpiresInSeconds()
                ))
                .user(user)
                .build());

        return new LoginResponse(
                keyPair.accessToken(),
                keyPair.refreshToken(),
                jwtProvider.getAccessTokenExpiresInSeconds(),
                user.getNickname()
        );
    }

    private RefreshTokenBody parseRefreshToken(String refreshToken) {
        try {
            return jwtProvider.parseRefreshToken(refreshToken);
        } catch (JwtException | IllegalArgumentException exception) {
            throw invalidRefreshTokenException();
        }
    }

    @Transactional
    public RefreshTokenRotation refreshToken(RefreshTokenRequest request) {
        RefreshTokenBody refreshTokenBody = parseRefreshToken(request.refreshToken());
        RefreshToken savedRefreshToken = refreshTokenRepository
                .findByRefreshTokenAndStatus(request.refreshToken(), RefreshTokenStatus.ACTIVE)
                .orElseThrow(this::invalidRefreshTokenException);

        if (savedRefreshToken.getRefreshTokenExpiredAt().isBefore(LocalDateTime.now())) {
            savedRefreshToken.expire();
            throw invalidRefreshTokenException();
        }

        User user = savedRefreshToken.getUser();
        if (!user.getEmail().equals(refreshTokenBody.email())) {
            throw invalidRefreshTokenException();
        }

        KeyPair keyPair = jwtProvider.createTokenPair(
                new AccessTokenBody(user.getEmail(), user.getRole())
        );
        RefreshToken rotatedRefreshToken = savedRefreshToken.rotate(
                keyPair.refreshToken(),
                LocalDateTime.now().plusSeconds(jwtProvider.getRefreshTokenExpiresInSeconds())
        );
        refreshTokenRepository.save(rotatedRefreshToken);

        return new RefreshTokenRotation(
                keyPair.accessToken(),
                keyPair.refreshToken(),
                jwtProvider.getAccessTokenExpiresInSeconds()
        );
    }

    private BusinessException invalidRefreshTokenException() {
        return new BusinessException(
                ErrorCode.UNVALID_REFRESH_TOKEN
        );
    }

    @Transactional(readOnly = true)
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.UNAUTHORIZED_USER
                ));
    }

    @Transactional
    public void logout(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.UNAUTHORIZED_USER
                ));

        refreshTokenRepository.deleteAll(
                refreshTokenRepository.findAllByUserAndStatus(user, RefreshTokenStatus.ACTIVE)
        );
    }
}
