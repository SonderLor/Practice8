package com.ecoscooter.billing.service;

import com.ecoscooter.billing.dto.PaymentDto;
import com.ecoscooter.billing.entity.Payment;
import com.ecoscooter.billing.entity.Payment.PaymentStatus;
import com.ecoscooter.billing.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;

    @Transactional
    public PaymentDto createPayment(Long rentalId, Long scooterId, String userId) {
        log.info("Creating payment for rental {}", rentalId);

        // Calculate amount (simplified - in production would be based on duration)
        BigDecimal amount = BigDecimal.valueOf(10.00); // Base fee

        Payment payment = Payment.builder()
                .rentalId(rentalId)
                .scooterId(scooterId)
                .userId(userId)
                .amount(amount)
                .paymentTime(LocalDateTime.now())
                .status(PaymentStatus.COMPLETED)
                .build();

        Payment saved = paymentRepository.save(payment);
        log.info("Payment created with id: {}", saved.getId());

        return mapToDto(saved);
    }

    @Transactional(readOnly = true)
    public List<PaymentDto> getUserPayments(String userId) {
        log.info("Fetching payments for user: {}", userId);
        return paymentRepository.findByUserId(userId).stream()
                .map(this::mapToDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PaymentDto> getAllPayments() {
        log.info("Fetching all payments");
        return paymentRepository.findAll().stream()
                .map(this::mapToDto)
                .toList();
    }

    private PaymentDto mapToDto(Payment payment) {
        return new PaymentDto(
                payment.getId(),
                payment.getRentalId(),
                payment.getScooterId(),
                payment.getUserId(),
                payment.getAmount(),
                payment.getPaymentTime(),
                payment.getStatus()
        );
    }
}

