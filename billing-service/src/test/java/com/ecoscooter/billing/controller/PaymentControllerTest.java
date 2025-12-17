package com.ecoscooter.billing.controller;

import com.ecoscooter.billing.dto.PaymentDto;
import com.ecoscooter.billing.entity.Payment.PaymentStatus;
import com.ecoscooter.billing.service.PaymentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PaymentController.class)
class PaymentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PaymentService paymentService;

    @Test
    void getAllPayments_ShouldReturnList() throws Exception {
        // Arrange
        List<PaymentDto> payments = List.of(
                new PaymentDto(1L, 100L, 10L, "user1",
                        BigDecimal.valueOf(10.00),
                        LocalDateTime.now(),
                        PaymentStatus.COMPLETED),
                new PaymentDto(2L, 200L, 20L, "user2",
                        BigDecimal.valueOf(15.00),
                        LocalDateTime.now(),
                        PaymentStatus.COMPLETED)
        );

        when(paymentService.getAllPayments()).thenReturn(payments);

        // Act & Assert
        mockMvc.perform(get("/billing/payments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[1].id").value(2));

        verify(paymentService, times(1)).getAllPayments();
    }

    @Test
    void getUserPayments_ShouldReturnUserPayments() throws Exception {
        // Arrange
        String userId = "user1";
        List<PaymentDto> payments = List.of(
                new PaymentDto(1L, 100L, 10L, userId,
                        BigDecimal.valueOf(10.00),
                        LocalDateTime.now(),
                        PaymentStatus.COMPLETED)
        );

        when(paymentService.getUserPayments(userId)).thenReturn(payments);

        // Act & Assert
        mockMvc.perform(get("/billing/payments/user/" + userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].userId").value(userId))
                .andExpect(jsonPath("$[0].status").value("COMPLETED"));

        verify(paymentService, times(1)).getUserPayments(userId);
    }

    @Test
    void getUserPayments_ShouldReturnEmptyList_WhenNoPayments() throws Exception {
        // Arrange
        String userId = "user1";
        when(paymentService.getUserPayments(userId)).thenReturn(List.of());

        // Act & Assert
        mockMvc.perform(get("/billing/payments/user/" + userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        verify(paymentService, times(1)).getUserPayments(userId);
    }
}

