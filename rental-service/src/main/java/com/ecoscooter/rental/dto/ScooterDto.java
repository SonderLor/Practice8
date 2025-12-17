package com.ecoscooter.rental.dto;

public record ScooterDto(
        Long id,
        String model,
        Integer batteryLevel,
        ScooterStatus status
) {
    public enum ScooterStatus {
        AVAILABLE,
        RENTED,
        MAINTENANCE
    }
}

