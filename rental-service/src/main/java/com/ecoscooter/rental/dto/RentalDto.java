package com.ecoscooter.rental.dto;

import com.ecoscooter.rental.entity.Rental.RentalStatus;

import java.time.LocalDateTime;

public record RentalDto(
        Long id,
        Long scooterId,
        String userId,
        LocalDateTime startTime,
        LocalDateTime endTime,
        RentalStatus status
) {
}

