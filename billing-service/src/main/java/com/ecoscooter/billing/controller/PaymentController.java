package com.ecoscooter.billing.controller;

import com.ecoscooter.billing.dto.PaymentDto;
import com.ecoscooter.billing.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/billing")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @GetMapping("/payments")
    public ResponseEntity<List<PaymentDto>> getAllPayments() {
        log.info("GET /billing/payments");
        List<PaymentDto> payments = paymentService.getAllPayments();
        return ResponseEntity.ok(payments);
    }

    @GetMapping("/payments/user/{userId}")
    public ResponseEntity<List<PaymentDto>> getUserPayments(@PathVariable String userId) {
        log.info("GET /billing/payments/user/{}", userId);
        List<PaymentDto> payments = paymentService.getUserPayments(userId);
        return ResponseEntity.ok(payments);
    }
}

