package com.ecoscooter.rental.service;

import com.ecoscooter.rental.client.ScooterClient;
import com.ecoscooter.rental.dto.RentalDto;
import com.ecoscooter.rental.dto.ScooterDto;
import com.ecoscooter.rental.dto.UpdateStatusRequest;
import com.ecoscooter.rental.entity.Rental;
import com.ecoscooter.rental.entity.Rental.RentalStatus;
import com.ecoscooter.rental.repository.RentalRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RentalServiceTest {

    @Mock
    private RentalRepository rentalRepository;

    @Mock
    private ScooterClient scooterClient;

    @Mock
    private KafkaTemplate<String, Object> kafkaTemplate;

    @InjectMocks
    private RentalService rentalService;

    private ScooterDto availableScooter;
    private ScooterDto rentedScooter;
    private Rental rental;

    @BeforeEach
    void setUp() {
        availableScooter = new ScooterDto(
                1L,
                "Xiaomi M365",
                80,
                ScooterDto.ScooterStatus.AVAILABLE
        );

        rentedScooter = new ScooterDto(
                1L,
                "Xiaomi M365",
                80,
                ScooterDto.ScooterStatus.RENTED
        );

        rental = Rental.builder()
                .id(1L)
                .scooterId(1L)
                .userId("user1")
                .startTime(LocalDateTime.now())
                .status(RentalStatus.ACTIVE)
                .build();
    }

    @Test
    void startRental_ShouldCreateRental_WhenScooterIsAvailable() {
        // Arrange
        Long scooterId = 1L;
        String userId = "user1";

        when(scooterClient.getScooter(scooterId)).thenReturn(availableScooter);
        when(scooterClient.updateStatus(eq(scooterId), any(UpdateStatusRequest.class)))
                .thenReturn(rentedScooter);
        when(rentalRepository.save(any(Rental.class))).thenReturn(rental);

        // Act
        RentalDto result = rentalService.startRental(scooterId, userId);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals(scooterId, result.scooterId());
        assertEquals(userId, result.userId());
        assertEquals(RentalStatus.ACTIVE, result.status());

        verify(scooterClient).getScooter(scooterId);
        verify(scooterClient).updateStatus(eq(scooterId), any(UpdateStatusRequest.class));
        verify(rentalRepository).save(any(Rental.class));
        verify(kafkaTemplate).send(eq("rental-events"), any());
    }

    @Test
    void startRental_ShouldThrowException_WhenScooterIsNotAvailable() {
        // Arrange
        Long scooterId = 1L;
        String userId = "user1";

        when(scooterClient.getScooter(scooterId)).thenReturn(rentedScooter);

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            rentalService.startRental(scooterId, userId);
        });

        assertEquals("Scooter is not available", exception.getMessage());
        verify(scooterClient).getScooter(scooterId);
        verify(scooterClient, never()).updateStatus(anyLong(), any());
        verify(rentalRepository, never()).save(any());
        verify(kafkaTemplate, never()).send(anyString(), any());
    }

    @Test
    void startRental_ShouldUpdateScooterStatusToRented() {
        // Arrange
        Long scooterId = 1L;
        String userId = "user1";

        when(scooterClient.getScooter(scooterId)).thenReturn(availableScooter);
        when(scooterClient.updateStatus(eq(scooterId), any(UpdateStatusRequest.class)))
                .thenReturn(rentedScooter);
        when(rentalRepository.save(any(Rental.class))).thenReturn(rental);

        ArgumentCaptor<UpdateStatusRequest> requestCaptor = 
                ArgumentCaptor.forClass(UpdateStatusRequest.class);

        // Act
        rentalService.startRental(scooterId, userId);

        // Assert
        verify(scooterClient).updateStatus(eq(scooterId), requestCaptor.capture());
        UpdateStatusRequest capturedRequest = requestCaptor.getValue();
        assertEquals(ScooterDto.ScooterStatus.RENTED, capturedRequest.status());
    }

    @Test
    void startRental_ShouldSendKafkaEvent() {
        // Arrange
        Long scooterId = 1L;
        String userId = "user1";

        when(scooterClient.getScooter(scooterId)).thenReturn(availableScooter);
        when(scooterClient.updateStatus(eq(scooterId), any(UpdateStatusRequest.class)))
                .thenReturn(rentedScooter);
        when(rentalRepository.save(any(Rental.class))).thenReturn(rental);

        // Act
        rentalService.startRental(scooterId, userId);

        // Assert
        verify(kafkaTemplate).send(eq("rental-events"), any());
    }

    @Test
    void endRental_ShouldCompleteRental_WhenRentalIsActive() {
        // Arrange
        Long rentalId = 1L;
        rental.setStatus(RentalStatus.ACTIVE);

        when(rentalRepository.findById(rentalId)).thenReturn(Optional.of(rental));
        when(scooterClient.updateStatus(eq(rental.getScooterId()), any(UpdateStatusRequest.class)))
                .thenReturn(availableScooter);
        when(rentalRepository.save(any(Rental.class))).thenReturn(rental);

        // Act
        RentalDto result = rentalService.endRental(rentalId);

        // Assert
        assertNotNull(result);
        assertNotNull(rental.getEndTime());
        assertEquals(RentalStatus.COMPLETED, rental.getStatus());
        
        verify(rentalRepository).findById(rentalId);
        verify(scooterClient).updateStatus(eq(rental.getScooterId()), any(UpdateStatusRequest.class));
        verify(rentalRepository).save(rental);
    }

    @Test
    void endRental_ShouldThrowException_WhenRentalNotFound() {
        // Arrange
        Long rentalId = 999L;
        when(rentalRepository.findById(rentalId)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            rentalService.endRental(rentalId);
        });

        assertEquals("Rental not found", exception.getMessage());
        verify(rentalRepository).findById(rentalId);
        verify(scooterClient, never()).updateStatus(anyLong(), any());
    }

    @Test
    void endRental_ShouldThrowException_WhenRentalIsNotActive() {
        // Arrange
        Long rentalId = 1L;
        rental.setStatus(RentalStatus.COMPLETED);

        when(rentalRepository.findById(rentalId)).thenReturn(Optional.of(rental));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            rentalService.endRental(rentalId);
        });

        assertEquals("Rental is not active", exception.getMessage());
        verify(rentalRepository).findById(rentalId);
        verify(scooterClient, never()).updateStatus(anyLong(), any());
    }

    @Test
    void endRental_ShouldUpdateScooterStatusToAvailable() {
        // Arrange
        Long rentalId = 1L;
        rental.setStatus(RentalStatus.ACTIVE);

        when(rentalRepository.findById(rentalId)).thenReturn(Optional.of(rental));
        when(scooterClient.updateStatus(eq(rental.getScooterId()), any(UpdateStatusRequest.class)))
                .thenReturn(availableScooter);
        when(rentalRepository.save(any(Rental.class))).thenReturn(rental);

        ArgumentCaptor<UpdateStatusRequest> requestCaptor = 
                ArgumentCaptor.forClass(UpdateStatusRequest.class);

        // Act
        rentalService.endRental(rentalId);

        // Assert
        verify(scooterClient).updateStatus(eq(rental.getScooterId()), requestCaptor.capture());
        UpdateStatusRequest capturedRequest = requestCaptor.getValue();
        assertEquals(ScooterDto.ScooterStatus.AVAILABLE, capturedRequest.status());
    }

    @Test
    void getUserActiveRentals_ShouldReturnActiveRentals() {
        // Arrange
        String userId = "user1";
        List<Rental> activeRentals = List.of(rental);

        when(rentalRepository.findByUserIdAndStatus(userId, RentalStatus.ACTIVE))
                .thenReturn(activeRentals);

        // Act
        List<RentalDto> result = rentalService.getUserActiveRentals(userId);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(userId, result.get(0).userId());
        assertEquals(RentalStatus.ACTIVE, result.get(0).status());
        
        verify(rentalRepository).findByUserIdAndStatus(userId, RentalStatus.ACTIVE);
    }

    @Test
    void getUserActiveRentals_ShouldReturnEmptyList_WhenNoActiveRentals() {
        // Arrange
        String userId = "user1";

        when(rentalRepository.findByUserIdAndStatus(userId, RentalStatus.ACTIVE))
                .thenReturn(List.of());

        // Act
        List<RentalDto> result = rentalService.getUserActiveRentals(userId);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(rentalRepository).findByUserIdAndStatus(userId, RentalStatus.ACTIVE);
    }
}

