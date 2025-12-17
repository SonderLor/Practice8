package com.ecoscooter.auth.dto;

public record LoginRequest(
        String username,
        String password
) {
}

