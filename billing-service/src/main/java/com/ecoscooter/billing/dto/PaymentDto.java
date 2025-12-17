package com.ecoscooter.billing.dto;

import com.ecoscooter.billing.entity.Payment.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentDto(
        Long id,
        Long rentalId,
        Long scooterId,
        String userId,
        BigDecimal amount,
        LocalDateTime paymentTime,
        PaymentStatus status
) {
}

