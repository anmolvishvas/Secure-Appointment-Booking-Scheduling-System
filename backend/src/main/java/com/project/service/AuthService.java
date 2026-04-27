package com.project.service;

import com.project.dto.request.LoginRequest;
import com.project.dto.request.RefreshTokenRequest;
import com.project.dto.request.RegisterRequest;
import com.project.dto.response.TokenResponse;
import com.project.entity.RefreshToken;
import com.project.entity.Role;
import com.project.entity.User;
import com.project.exception.BusinessRuleException;
import com.project.repository.RefreshTokenRepository;
import com.project.repository.UserRepository;
import com.project.security.CustomUserDetailsService;
import com.project.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final CustomUserDetailsService userDetailsService;

    @Value("${app.security.refresh-ttl-days:14}")
    private long refreshTtlDays;

    private static final SecureRandom RANDOM = new SecureRandom();

    @Transactional
    public TokenResponse register(RegisterRequest request) {
        if (request.getRole() != Role.CUSTOMER) {
            throw new BusinessRuleException("Self-registration is only allowed for CUSTOMER accounts");
        }
        if (userRepository.existsByEmail(request.getEmail().trim().toLowerCase())) {
            throw new BusinessRuleException("Email already registered");
        }
        Instant now = Instant.now();
        User user = User.builder()
                .email(request.getEmail().trim().toLowerCase())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role(Role.CUSTOMER)
                .active(true)
                .fullName(request.getFullName().trim())
                .createdAt(now)
                .updatedAt(now)
                .build();
        user = userRepository.save(user);
        log.info("Registered customer user id={}", user.getId());
        return issueTokens(user);
    }

    @Transactional
    public TokenResponse login(LoginRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, request.getPassword()));
        User user = userDetailsService.loadUserEntityByEmail(email);
        if (!user.isActive()) {
            throw new BusinessRuleException("Account is deactivated");
        }
        return issueTokens(user);
    }

    @Transactional
    public TokenResponse refresh(RefreshTokenRequest request) {
        RefreshToken rt = refreshTokenRepository.findByTokenAndRevokedFalse(request.getRefreshToken())
                .orElseThrow(() -> new BusinessRuleException("Invalid refresh token"));
        if (rt.getExpiresAt().isBefore(Instant.now())) {
            throw new BusinessRuleException("Refresh token expired");
        }
        rt.setRevoked(true);
        refreshTokenRepository.save(rt);
        User user = rt.getUser();
        if (!user.isActive()) {
            throw new BusinessRuleException("Account is deactivated");
        }
        return issueTokens(user);
    }

    private TokenResponse issueTokens(User user) {
        String access = jwtUtil.generateAccessToken(user.getId(), user.getEmail(), user.getRole());
        String refreshRaw = randomToken();
        Instant exp = Instant.now().plusSeconds(refreshTtlDays * 86400L);
        refreshTokenRepository.save(RefreshToken.builder()
                .token(refreshRaw)
                .user(user)
                .expiresAt(exp)
                .revoked(false)
                .build());
        return TokenResponse.builder()
                .accessToken(access)
                .refreshToken(refreshRaw)
                .tokenType("Bearer")
                .expiresInSeconds(jwtUtil.getAccessTtlSeconds())
                .build();
    }

    private static String randomToken() {
        byte[] buf = new byte[48];
        RANDOM.nextBytes(buf);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(buf) + UUID.randomUUID();
    }
}
