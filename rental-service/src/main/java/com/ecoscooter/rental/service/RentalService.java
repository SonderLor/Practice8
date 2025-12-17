package com.ecoscooter.rental.service;

import com.ecoscooter.rental.client.ScooterClient;
import com.ecoscooter.rental.dto.RentalDto;
import com.ecoscooter.rental.dto.ScooterDto;
import com.ecoscooter.rental.dto.UpdateStatusRequest;
import com.ecoscooter.rental.entity.Rental;
import com.ecoscooter.rental.entity.Rental.RentalStatus;
import com.ecoscooter.rental.event.RentalStartedEvent;
import com.ecoscooter.rental.repository.RentalRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class RentalService {

    private final RentalRepository rentalRepository;
    private final ScooterClient scooterClient;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Transactional
    public RentalDto startRental(Long scooterId, String userId) {
        log.info("Starting rental for scooter {} by user {}", scooterId, userId);

        // 1. Check scooter availability via Feign
        ScooterDto scooter = scooterClient.getScooter(scooterId);
        if (scooter.status() != ScooterDto.ScooterStatus.AVAILABLE) {
            log.warn("Scooter {} is not available", scooterId);
            throw new RuntimeException("Scooter is not available");
        }

        // 2. Update scooter status to RENTED
        UpdateStatusRequest updateRequest = new UpdateStatusRequest(ScooterDto.ScooterStatus.RENTED);
        scooterClient.updateStatus(scooterId, updateRequest);
        log.info("Scooter {} status updated to RENTED", scooterId);

        // 3. Create rental record
        Rental rental = Rental.builder()
                .scooterId(scooterId)
                .userId(userId)
                .startTime(LocalDateTime.now())
                .status(RentalStatus.ACTIVE)
                .build();

        Rental saved = rentalRepository.save(rental);
        log.info("Rental created with id: {}", saved.getId());

        // 4. Send Kafka event
        RentalStartedEvent event = new RentalStartedEvent(
                saved.getId(),
                scooterId,
                userId,
                saved.getStartTime()
        );
        kafkaTemplate.send("rental-events", event);
        log.info("RentalStartedEvent sent to Kafka for rental {}", saved.getId());

        return mapToDto(saved);
    }

    @Transactional
    public RentalDto endRental(Long rentalId) {
        log.info("Ending rental {}", rentalId);

        Rental rental = rentalRepository.findById(rentalId)
                .orElseThrow(() -> new RuntimeException("Rental not found"));

        if (rental.getStatus() != RentalStatus.ACTIVE) {
            throw new RuntimeException("Rental is not active");
        }

        rental.setEndTime(LocalDateTime.now());
        rental.setStatus(RentalStatus.COMPLETED);

        // Update scooter status back to AVAILABLE
        UpdateStatusRequest updateRequest = new UpdateStatusRequest(ScooterDto.ScooterStatus.AVAILABLE);
        scooterClient.updateStatus(rental.getScooterId(), updateRequest);

        Rental updated = rentalRepository.save(rental);
        log.info("Rental {} completed", rentalId);

        return mapToDto(updated);
    }

    @Transactional(readOnly = true)
    public List<RentalDto> getUserActiveRentals(String userId) {
        log.info("Fetching active rentals for user {}", userId);
        return rentalRepository.findByUserIdAndStatus(userId, RentalStatus.ACTIVE)
                .stream()
                .map(this::mapToDto)
                .toList();
    }

    private RentalDto mapToDto(Rental rental) {
        return new RentalDto(
                rental.getId(),
                rental.getScooterId(),
                rental.getUserId(),
                rental.getStartTime(),
                rental.getEndTime(),
                rental.getStatus()
        );
    }
}

