package com.ecoscooter.auth.dto;

public record AuthResponse(
        String token,
        String type,
        long expiresIn
) {
}

