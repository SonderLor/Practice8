package com.ecoscooter.billing.listener;

import com.ecoscooter.billing.dto.PaymentDto;
import com.ecoscooter.billing.entity.Payment.PaymentStatus;
import com.ecoscooter.billing.event.RentalStartedEvent;
import com.ecoscooter.billing.service.PaymentService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class RentalEventListenerTest {

    @Mock
    private PaymentService paymentService;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private RentalEventListener rentalEventListener;

    private RentalStartedEvent event;
    private String eventJson;

    @BeforeEach
    void setUp() throws Exception {
        event = new RentalStartedEvent(
                1L,
                10L,
                "user1",
                LocalDateTime.now()
        );

        eventJson = "{\"rentalId\":1,\"scooterId\":10,\"userId\":\"user1\",\"startTime\":\"2024-01-15T10:30:00\"}";

        when(objectMapper.readValue(anyString(), eq(RentalStartedEvent.class)))
                .thenReturn(event);
    }

    @Test
    void handleRentalStarted_ShouldProcessEvent_WhenMessageIsValid() throws Exception {
        // Arrange
        PaymentDto paymentDto = new PaymentDto(
                1L,
                event.rentalId(),
                event.scooterId(),
                event.userId(),
                BigDecimal.valueOf(10.00),
                LocalDateTime.now(),
                PaymentStatus.COMPLETED
        );

        when(paymentService.createPayment(anyLong(), anyLong(), anyString()))
                .thenReturn(paymentDto);

        // Act
        rentalEventListener.handleRentalStarted(eventJson);

        // Assert
        verify(objectMapper).readValue(eventJson, RentalStartedEvent.class);
        verify(paymentService).createPayment(
                event.rentalId(),
                event.scooterId(),
                event.userId()
        );
    }

    @Test
    void handleRentalStarted_ShouldHandleException_WhenJsonIsInvalid() throws Exception {
        // Arrange
        String invalidJson = "invalid-json";
        when(objectMapper.readValue(invalidJson, RentalStartedEvent.class))
                .thenThrow(new RuntimeException("Invalid JSON"));

        // Act
        rentalEventListener.handleRentalStarted(invalidJson);

        // Assert
        verify(objectMapper).readValue(invalidJson, RentalStartedEvent.class);
        verify(paymentService, never()).createPayment(anyLong(), anyLong(), anyString());
    }

    @Test
    void handleRentalStarted_ShouldHandleException_WhenPaymentServiceFails() throws Exception {
        // Arrange
        when(paymentService.createPayment(anyLong(), anyLong(), anyString()))
                .thenThrow(new RuntimeException("Database error"));

        // Act
        rentalEventListener.handleRentalStarted(eventJson);

        // Assert
        verify(objectMapper).readValue(eventJson, RentalStartedEvent.class);
        verify(paymentService).createPayment(anyLong(), anyLong(), anyString());
    }

    @Test
    void handleRentalStarted_ShouldDeserializeCorrectFields() throws Exception {
        // Arrange
        PaymentDto paymentDto = new PaymentDto(
                1L, 1L, 10L, "user1",
                BigDecimal.valueOf(10.00),
                LocalDateTime.now(),
                PaymentStatus.COMPLETED
        );

        when(paymentService.createPayment(1L, 10L, "user1"))
                .thenReturn(paymentDto);

        // Act
        rentalEventListener.handleRentalStarted(eventJson);

        // Assert
        verify(paymentService).createPayment(1L, 10L, "user1");
    }

    @Test
    void handleRentalStarted_ShouldNotThrowException_WhenProcessingFails() throws Exception {
        // Arrange
        when(objectMapper.readValue(anyString(), eq(RentalStartedEvent.class)))
                .thenThrow(new RuntimeException("Unexpected error"));

        // Act & Assert - should not throw exception
        try {
            rentalEventListener.handleRentalStarted(eventJson);
        } catch (Exception e) {
            // If exception is thrown, test should fail
            throw new AssertionError("handleRentalStarted should not throw exception", e);
        }

        verify(objectMapper).readValue(eventJson, RentalStartedEvent.class);
        verify(paymentService, never()).createPayment(anyLong(), anyLong(), anyString());
    }

    @Test
    void handleRentalStarted_ShouldCallPaymentServiceWithEventData() throws Exception {
        // Arrange
        RentalStartedEvent customEvent = new RentalStartedEvent(
                999L,
                777L,
                "customUser",
                LocalDateTime.now()
        );

        when(objectMapper.readValue(anyString(), eq(RentalStartedEvent.class)))
                .thenReturn(customEvent);

        PaymentDto paymentDto = new PaymentDto(
                1L,
                customEvent.rentalId(),
                customEvent.scooterId(),
                customEvent.userId(),
                BigDecimal.valueOf(10.00),
                LocalDateTime.now(),
                PaymentStatus.COMPLETED
        );

        when(paymentService.createPayment(999L, 777L, "customUser"))
                .thenReturn(paymentDto);

        // Act
        rentalEventListener.handleRentalStarted(eventJson);

        // Assert
        verify(paymentService).createPayment(999L, 777L, "customUser");
    }
}

