package com.ecoscooter.rental.controller;

import com.ecoscooter.rental.dto.RentalDto;
import com.ecoscooter.rental.dto.StartRentalRequest;
import com.ecoscooter.rental.entity.Rental.RentalStatus;
import com.ecoscooter.rental.service.RentalService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RentalController.class)
class RentalControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private RentalService rentalService;

    @Test
    void startRental_ShouldReturnRental_WhenSuccessful() throws Exception {
        // Arrange
        StartRentalRequest request = new StartRentalRequest(1L, "user1");
        RentalDto rentalDto = new RentalDto(
                1L, 1L, "user1",
                LocalDateTime.now(),
                null,
                RentalStatus.ACTIVE
        );

        when(rentalService.startRental(anyLong(), anyString())).thenReturn(rentalDto);

        // Act & Assert
        mockMvc.perform(post("/rentals/start")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.scooterId").value(1))
                .andExpect(jsonPath("$.userId").value("user1"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        verify(rentalService, times(1)).startRental(1L, "user1");
    }

    @Test
    void endRental_ShouldReturnCompletedRental() throws Exception {
        // Arrange
        RentalDto rentalDto = new RentalDto(
                1L, 1L, "user1",
                LocalDateTime.now(),
                LocalDateTime.now(),
                RentalStatus.COMPLETED
        );

        when(rentalService.endRental(1L)).thenReturn(rentalDto);

        // Act & Assert
        mockMvc.perform(post("/rentals/1/end"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        verify(rentalService, times(1)).endRental(1L);
    }

    @Test
    void getUserActiveRentals_ShouldReturnList() throws Exception {
        // Arrange
        String userId = "user1";
        List<RentalDto> rentals = List.of(
                new RentalDto(1L, 1L, userId, LocalDateTime.now(), null, RentalStatus.ACTIVE)
        );

        when(rentalService.getUserActiveRentals(userId)).thenReturn(rentals);

        // Act & Assert
        mockMvc.perform(get("/rentals/user/" + userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].userId").value(userId))
                .andExpect(jsonPath("$[0].status").value("ACTIVE"));

        verify(rentalService, times(1)).getUserActiveRentals(userId);
    }
}

