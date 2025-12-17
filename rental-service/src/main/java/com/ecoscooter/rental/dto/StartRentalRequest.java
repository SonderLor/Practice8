package com.ecoscooter.rental.dto;

public record StartRentalRequest(
        Long scooterId,
        String userId
) {
}

