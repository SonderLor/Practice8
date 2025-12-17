package com.ecoscooter.billing.event;

import java.time.LocalDateTime;

public record RentalStartedEvent(
        Long rentalId,
        Long scooterId,
        String userId,
        LocalDateTime startTime
) {
}

