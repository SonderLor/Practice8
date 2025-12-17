package com.ecoscooter.scooter.dto;

import com.ecoscooter.scooter.entity.Scooter.ScooterStatus;

public record UpdateStatusRequest(
        ScooterStatus status
) {
}

