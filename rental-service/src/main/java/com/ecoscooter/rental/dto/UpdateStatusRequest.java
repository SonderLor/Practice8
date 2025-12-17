package com.ecoscooter.rental.dto;

public record UpdateStatusRequest(
        ScooterDto.ScooterStatus status
) {
}

