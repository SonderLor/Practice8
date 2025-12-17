package com.ecoscooter.auth.service;

import com.ecoscooter.auth.dto.AuthResponse;
import com.ecoscooter.auth.dto.LoginRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    public AuthResponse login(LoginRequest request) {
        // In production, validate against user database
        // For demo purposes, accepting any username with password "password"
        if (!"password".equals(request.password())) {
            log.warn("Invalid login attempt for user: {}", request.username());
            throw new RuntimeException("Invalid credentials");
        }

        String token = jwtService.generateToken(request.username());
        long expiresIn = jwtService.getExpirationTime();

        log.info("User {} successfully authenticated", request.username());
        return new AuthResponse(token, "Bearer", expiresIn);
    }

    public void logout(String username) {
        jwtService.invalidateToken(username);
        log.info("User {} logged out", username);
    }
}

