package com.ecoscooter.billing.service;

import com.ecoscooter.billing.dto.PaymentDto;
import com.ecoscooter.billing.entity.Payment;
import com.ecoscooter.billing.entity.Payment.PaymentStatus;
import com.ecoscooter.billing.repository.PaymentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    @InjectMocks
    private PaymentService paymentService;

    private Payment payment;

    @BeforeEach
    void setUp() {
        payment = Payment.builder()
                .id(1L)
                .rentalId(100L)
                .scooterId(10L)
                .userId("user1")
                .amount(BigDecimal.valueOf(10.00))
                .paymentTime(LocalDateTime.now())
                .status(PaymentStatus.COMPLETED)
                .build();
    }

    @Test
    void createPayment_ShouldCreateAndReturnPayment() {
        // Arrange
        Long rentalId = 100L;
        Long scooterId = 10L;
        String userId = "user1";

        when(paymentRepository.save(any(Payment.class))).thenReturn(payment);

        // Act
        PaymentDto result = paymentService.createPayment(rentalId, scooterId, userId);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals(rentalId, result.rentalId());
        assertEquals(scooterId, result.scooterId());
        assertEquals(userId, result.userId());
        assertEquals(BigDecimal.valueOf(10.00), result.amount());
        assertEquals(PaymentStatus.COMPLETED, result.status());

        verify(paymentRepository, times(1)).save(any(Payment.class));
    }

    @Test
    void createPayment_ShouldSetCorrectAmount() {
        // Arrange
        Long rentalId = 100L;
        Long scooterId = 10L;
        String userId = "user1";

        ArgumentCaptor<Payment> paymentCaptor = ArgumentCaptor.forClass(Payment.class);
        when(paymentRepository.save(paymentCaptor.capture())).thenReturn(payment);

        // Act
        paymentService.createPayment(rentalId, scooterId, userId);

        // Assert
        Payment capturedPayment = paymentCaptor.getValue();
        assertEquals(BigDecimal.valueOf(10.00), capturedPayment.getAmount());
    }

    @Test
    void createPayment_ShouldSetStatusToCompleted() {
        // Arrange
        Long rentalId = 100L;
        Long scooterId = 10L;
        String userId = "user1";

        ArgumentCaptor<Payment> paymentCaptor = ArgumentCaptor.forClass(Payment.class);
        when(paymentRepository.save(paymentCaptor.capture())).thenReturn(payment);

        // Act
        paymentService.createPayment(rentalId, scooterId, userId);

        // Assert
        Payment capturedPayment = paymentCaptor.getValue();
        assertEquals(PaymentStatus.COMPLETED, capturedPayment.getStatus());
        assertNotNull(capturedPayment.getPaymentTime());
    }

    @Test
    void createPayment_ShouldSetPaymentTime() {
        // Arrange
        Long rentalId = 100L;
        Long scooterId = 10L;
        String userId = "user1";

        ArgumentCaptor<Payment> paymentCaptor = ArgumentCaptor.forClass(Payment.class);
        when(paymentRepository.save(paymentCaptor.capture())).thenReturn(payment);

        LocalDateTime beforeCall = LocalDateTime.now();

        // Act
        paymentService.createPayment(rentalId, scooterId, userId);

        // Assert
        Payment capturedPayment = paymentCaptor.getValue();
        assertNotNull(capturedPayment.getPaymentTime());
        assertTrue(capturedPayment.getPaymentTime().isAfter(beforeCall.minusSeconds(1)));
        assertTrue(capturedPayment.getPaymentTime().isBefore(LocalDateTime.now().plusSeconds(1)));
    }

    @Test
    void getUserPayments_ShouldReturnPaymentsForUser() {
        // Arrange
        String userId = "user1";
        List<Payment> payments = List.of(payment);

        when(paymentRepository.findByUserId(userId)).thenReturn(payments);

        // Act
        List<PaymentDto> result = paymentService.getUserPayments(userId);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(userId, result.get(0).userId());
        assertEquals(PaymentStatus.COMPLETED, result.get(0).status());

        verify(paymentRepository, times(1)).findByUserId(userId);
    }

    @Test
    void getUserPayments_ShouldReturnEmptyList_WhenNoPayments() {
        // Arrange
        String userId = "user1";

        when(paymentRepository.findByUserId(userId)).thenReturn(List.of());

        // Act
        List<PaymentDto> result = paymentService.getUserPayments(userId);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(paymentRepository, times(1)).findByUserId(userId);
    }

    @Test
    void getAllPayments_ShouldReturnAllPayments() {
        // Arrange
        Payment payment2 = Payment.builder()
                .id(2L)
                .rentalId(200L)
                .scooterId(20L)
                .userId("user2")
                .amount(BigDecimal.valueOf(15.00))
                .paymentTime(LocalDateTime.now())
                .status(PaymentStatus.COMPLETED)
                .build();

        List<Payment> payments = List.of(payment, payment2);
        when(paymentRepository.findAll()).thenReturn(payments);

        // Act
        List<PaymentDto> result = paymentService.getAllPayments();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(paymentRepository, times(1)).findAll();
    }

    @Test
    void getAllPayments_ShouldReturnEmptyList_WhenNoPayments() {
        // Arrange
        when(paymentRepository.findAll()).thenReturn(List.of());

        // Act
        List<PaymentDto> result = paymentService.getAllPayments();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(paymentRepository, times(1)).findAll();
    }

    @Test
    void createPayment_ShouldSavePaymentWithAllFields() {
        // Arrange
        Long rentalId = 100L;
        Long scooterId = 10L;
        String userId = "user1";

        ArgumentCaptor<Payment> paymentCaptor = ArgumentCaptor.forClass(Payment.class);
        when(paymentRepository.save(paymentCaptor.capture())).thenReturn(payment);

        // Act
        paymentService.createPayment(rentalId, scooterId, userId);

        // Assert
        Payment capturedPayment = paymentCaptor.getValue();
        assertEquals(rentalId, capturedPayment.getRentalId());
        assertEquals(scooterId, capturedPayment.getScooterId());
        assertEquals(userId, capturedPayment.getUserId());
        assertNotNull(capturedPayment.getAmount());
        assertNotNull(capturedPayment.getPaymentTime());
        assertNotNull(capturedPayment.getStatus());
    }
}

