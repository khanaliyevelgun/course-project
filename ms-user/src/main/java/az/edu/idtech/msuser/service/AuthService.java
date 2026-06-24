package az.edu.idtech.msuser.service;

import az.edu.idtech.msuser.config.JwtProperties;
import az.edu.idtech.msuser.exception.ConflictException;
import az.edu.idtech.msuser.exception.InvalidTokenException;
import az.edu.idtech.msuser.exception.ResourceNotFoundException;
import az.edu.idtech.msuser.model.dto.request.LoginRequest;
import az.edu.idtech.msuser.model.dto.request.RefreshRequest;
import az.edu.idtech.msuser.model.dto.request.RegisterRequest;
import az.edu.idtech.msuser.model.dto.response.AuthResponse;
import az.edu.idtech.msuser.model.entity.RefreshTokenEntity;
import az.edu.idtech.msuser.model.entity.UserEntity;
import az.edu.idtech.msuser.repository.RefreshTokenRepository;
import az.edu.idtech.msuser.repository.UserRepository;
import az.edu.idtech.msuser.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;

import static az.edu.idtech.msuser.model.constants.ExceptionMessages.EMAIL_IN_USE;
import static az.edu.idtech.msuser.model.constants.ExceptionMessages.REFRESH_TOKEN_INVALID;
import static az.edu.idtech.msuser.model.constants.ExceptionMessages.REFRESH_TOKEN_NOT_RECOGNIZED;
import static az.edu.idtech.msuser.model.constants.ExceptionMessages.REFRESH_TOKEN_NO_LONGER_VALID;
import static az.edu.idtech.msuser.model.constants.ExceptionMessages.USERNAME_TAKEN;
import static az.edu.idtech.msuser.model.constants.ExceptionMessages.USER_NOT_FOUND;
import static az.edu.idtech.msuser.model.enumeration.Role.CUSTOMER;
import static java.lang.Boolean.TRUE;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final JwtProperties jwtProperties;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new ConflictException(EMAIL_IN_USE.formatted(request.email()));
        }
        if (userRepository.existsByUsername(request.username())) {
            throw new ConflictException(USERNAME_TAKEN.formatted(request.username()));
        }
        UserEntity user = UserEntity.builder()
                .username(request.username())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .firstname(request.firstname())
                .lastname(request.lastname())
                .role(CUSTOMER)
                .build();
        userRepository.save(user);
        return issueTokens(user);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.email(), request.password()));
        UserEntity user = userRepository.findByEmail(request.email()).orElseThrow(() -> new ResourceNotFoundException(USER_NOT_FOUND));
        return issueTokens(user);
    }

    @Transactional
    public AuthResponse refresh(RefreshRequest request) {
        String token = request.refreshToken();
        if (!jwtUtil.isTokenValid(token)) {
            throw new InvalidTokenException(REFRESH_TOKEN_INVALID);
        }
        RefreshTokenEntity stored = refreshTokenRepository.findByToken(token)
                .orElseThrow(() -> new InvalidTokenException(REFRESH_TOKEN_NOT_RECOGNIZED));
        if (TRUE.equals(stored.getRevoked())
                || stored.getExpiresAt().isBefore(Instant.now())) {
            throw new InvalidTokenException(REFRESH_TOKEN_NO_LONGER_VALID);
        }
        stored.setRevoked(true);
        refreshTokenRepository.save(stored);

        return issueTokens(stored.getUser());
    }

    @Transactional
    public void logout(RefreshRequest request) {
        refreshTokenRepository.findByToken(request.refreshToken())
                .ifPresent(token -> {
                    token.setRevoked(true);
                    refreshTokenRepository.save(token);
                });
    }
    /*@Transactional
public void logout(RefreshRequest request) {
    RefreshTokenEntity token = refreshTokenRepository.findByToken(request.refreshToken())
            .orElseThrow(() -> new InvalidTokenException(REFRESH_TOKEN_NOT_RECOGNIZED));
    token.setRevoked(true);
    refreshTokenRepository.save(token);
}*/

    private AuthResponse issueTokens(UserEntity user) {
        String accessToken = jwtUtil.generateAccessToken(user);
        String refreshToken = jwtUtil.generateRefreshToken(user);

        Instant expiresAt = Instant.now()
                .plus(Duration.ofMillis(jwtProperties.refreshToken().expiration()));
        refreshTokenRepository.deleteAllByUser(user);
        RefreshTokenEntity entity = RefreshTokenEntity.builder()
                .token(refreshToken)
                .user(user)
                .expiresAt(expiresAt)
                .revoked(false)
                .build();
        refreshTokenRepository.save(entity);
        return AuthResponse.bearer(accessToken, refreshToken);
    }
}
