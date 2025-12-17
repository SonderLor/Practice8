package com.ecoscooter.scooter.dto;

import com.ecoscooter.scooter.entity.Scooter.ScooterStatus;

public record ScooterDto(
        Long id,
        String model,
        Integer batteryLevel,
        ScooterStatus status
) {
}

