package com.ecoscooter.scooter.service;

import com.ecoscooter.scooter.dto.ScooterDto;
import com.ecoscooter.scooter.entity.Scooter;
import com.ecoscooter.scooter.entity.Scooter.ScooterStatus;
import com.ecoscooter.scooter.repository.ScooterRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ScooterServiceTest {

    @Mock
    private ScooterRepository scooterRepository;

    @InjectMocks
    private ScooterService scooterService;

    private Scooter testScooter;

    @BeforeEach
    void setUp() {
        testScooter = Scooter.builder()
                .id(1L)
                .model("Xiaomi M365")
                .batteryLevel(80)
                .status(ScooterStatus.AVAILABLE)
                .build();
    }

    @Test
    void getScooter_ShouldReturnScooter_WhenExists() {
        // Arrange
        when(scooterRepository.findById(1L)).thenReturn(Optional.of(testScooter));

        // Act
        ScooterDto result = scooterService.getScooter(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals("Xiaomi M365", result.model());
        assertEquals(80, result.batteryLevel());
        assertEquals(ScooterStatus.AVAILABLE, result.status());
        verify(scooterRepository, times(1)).findById(1L);
    }

    @Test
    void getScooter_ShouldThrowException_WhenNotFound() {
        // Arrange
        when(scooterRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () -> scooterService.getScooter(999L));
        verify(scooterRepository, times(1)).findById(999L);
    }

    @Test
    void getAllScooters_ShouldReturnList() {
        // Arrange
        List<Scooter> scooters = List.of(testScooter);
        when(scooterRepository.findAll()).thenReturn(scooters);

        // Act
        List<ScooterDto> result = scooterService.getAllScooters();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Xiaomi M365", result.get(0).model());
        verify(scooterRepository, times(1)).findAll();
    }

    @Test
    void getAvailableScooters_ShouldReturnOnlyAvailable() {
        // Arrange
        List<Scooter> availableScooters = List.of(testScooter);
        when(scooterRepository.findByStatus(ScooterStatus.AVAILABLE)).thenReturn(availableScooters);

        // Act
        List<ScooterDto> result = scooterService.getAvailableScooters();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(ScooterStatus.AVAILABLE, result.get(0).status());
        verify(scooterRepository, times(1)).findByStatus(ScooterStatus.AVAILABLE);
    }

    @Test
    void updateStatus_ShouldChangeStatus_WhenScooterExists() {
        // Arrange
        when(scooterRepository.findById(1L)).thenReturn(Optional.of(testScooter));
        when(scooterRepository.save(any(Scooter.class))).thenReturn(testScooter);

        // Act
        ScooterDto result = scooterService.updateStatus(1L, ScooterStatus.RENTED);

        // Assert
        assertNotNull(result);
        assertEquals(ScooterStatus.RENTED, testScooter.getStatus());
        verify(scooterRepository, times(1)).findById(1L);
        verify(scooterRepository, times(1)).save(testScooter);
    }

    @Test
    void createScooter_ShouldCreateAndReturnDto() {
        // Arrange
        Scooter newScooter = Scooter.builder()
                .id(2L)
                .model("Ninebot ES2")
                .batteryLevel(100)
                .status(ScooterStatus.AVAILABLE)
                .build();
        
        when(scooterRepository.save(any(Scooter.class))).thenReturn(newScooter);

        // Act
        ScooterDto result = scooterService.createScooter("Ninebot ES2", 100);

        // Assert
        assertNotNull(result);
        assertEquals(2L, result.id());
        assertEquals("Ninebot ES2", result.model());
        assertEquals(100, result.batteryLevel());
        assertEquals(ScooterStatus.AVAILABLE, result.status());
        verify(scooterRepository, times(1)).save(any(Scooter.class));
    }
}

