package com.ecoscooter.scooter.controller;

import com.ecoscooter.scooter.dto.ScooterDto;
import com.ecoscooter.scooter.dto.UpdateStatusRequest;
import com.ecoscooter.scooter.entity.Scooter.ScooterStatus;
import com.ecoscooter.scooter.service.ScooterService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ScooterController.class)
class ScooterControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ScooterService scooterService;

    @Test
    void getScooter_ShouldReturnScooter_WhenExists() throws Exception {
        // Arrange
        ScooterDto scooterDto = new ScooterDto(1L, "Xiaomi M365", 80, ScooterStatus.AVAILABLE);
        when(scooterService.getScooter(1L)).thenReturn(scooterDto);

        // Act & Assert
        mockMvc.perform(get("/scooters/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.model").value("Xiaomi M365"))
                .andExpect(jsonPath("$.batteryLevel").value(80))
                .andExpect(jsonPath("$.status").value("AVAILABLE"));

        verify(scooterService, times(1)).getScooter(1L);
    }

    @Test
    void getAllScooters_ShouldReturnList() throws Exception {
        // Arrange
        List<ScooterDto> scooters = List.of(
                new ScooterDto(1L, "Xiaomi M365", 80, ScooterStatus.AVAILABLE),
                new ScooterDto(2L, "Ninebot ES2", 100, ScooterStatus.RENTED)
        );
        when(scooterService.getAllScooters()).thenReturn(scooters);

        // Act & Assert
        mockMvc.perform(get("/scooters"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[1].id").value(2));

        verify(scooterService, times(1)).getAllScooters();
    }

    @Test
    void getAvailableScooters_ShouldReturnOnlyAvailable() throws Exception {
        // Arrange
        List<ScooterDto> scooters = List.of(
                new ScooterDto(1L, "Xiaomi M365", 80, ScooterStatus.AVAILABLE)
        );
        when(scooterService.getAvailableScooters()).thenReturn(scooters);

        // Act & Assert
        mockMvc.perform(get("/scooters/available"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].status").value("AVAILABLE"));

        verify(scooterService, times(1)).getAvailableScooters();
    }

    @Test
    void updateStatus_ShouldReturnUpdatedScooter() throws Exception {
        // Arrange
        UpdateStatusRequest request = new UpdateStatusRequest(ScooterStatus.RENTED);
        ScooterDto updatedScooter = new ScooterDto(1L, "Xiaomi M365", 80, ScooterStatus.RENTED);

        when(scooterService.updateStatus(eq(1L), any(ScooterStatus.class)))
                .thenReturn(updatedScooter);

        // Act & Assert
        mockMvc.perform(put("/scooters/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("RENTED"));

        verify(scooterService, times(1)).updateStatus(eq(1L), eq(ScooterStatus.RENTED));
    }
}

