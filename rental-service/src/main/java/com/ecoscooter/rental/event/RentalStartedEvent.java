package com.ecoscooter.rental.event;

import java.time.LocalDateTime;

public record RentalStartedEvent(
        Long rentalId,
        Long scooterId,
        String userId,
        LocalDateTime startTime
) {
}

