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
import az.edu.idtech.msuser.model.enumeration.Role;
import az.edu.idtech.msuser.repository.RefreshTokenRepository;
import az.edu.idtech.msuser.repository.UserRepository;
import az.edu.idtech.msuser.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;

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
            throw new ConflictException("Email already in use: " + request.email());
        }
        if (userRepository.existsByUsername(request.username())) {
            throw new ConflictException("Username already taken: " + request.username());
        }

        UserEntity user = UserEntity.builder()
                .username(request.username())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .firstname(request.firstname())
                .lastname(request.lastname())
                .role(Role.CUSTOMER)
                .build();

        userRepository.save(user);
        return issueTokens(user);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password()));

        UserEntity user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return issueTokens(user);
    }

    @Transactional
    public AuthResponse refresh(RefreshRequest request) {
        String token = request.refreshToken();

        if (!jwtUtil.isTokenValid(token)) {
            throw new InvalidTokenException("Refresh token is invalid or expired");
        }

        RefreshTokenEntity stored = refreshTokenRepository.findByToken(token)
                .orElseThrow(() -> new InvalidTokenException("Refresh token not recognized"));

        if (Boolean.TRUE.equals(stored.getRevoked())
                || stored.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new InvalidTokenException("Refresh token is no longer valid");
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

    private AuthResponse issueTokens(UserEntity user) {
        String accessToken = jwtUtil.generateAccessToken(user);
        String refreshToken = jwtUtil.generateRefreshToken(user);

        LocalDateTime expiresAt = LocalDateTime.now()
                .plus(Duration.ofMillis(jwtProperties.refreshToken().expiration()));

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
