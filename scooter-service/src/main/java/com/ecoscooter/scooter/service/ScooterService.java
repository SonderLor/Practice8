package com.ecoscooter.scooter.service;

import com.ecoscooter.scooter.dto.ScooterDto;
import com.ecoscooter.scooter.entity.Scooter;
import com.ecoscooter.scooter.entity.Scooter.ScooterStatus;
import com.ecoscooter.scooter.repository.ScooterRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ScooterService {

    private final ScooterRepository scooterRepository;

    @Transactional(readOnly = true)
    public ScooterDto getScooter(Long id) {
        log.info("Fetching scooter with id: {}", id);
        Scooter scooter = scooterRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Scooter not found with id: " + id));
        return mapToDto(scooter);
    }

    @Transactional(readOnly = true)
    public List<ScooterDto> getAllScooters() {
        log.info("Fetching all scooters");
        return scooterRepository.findAll().stream()
                .map(this::mapToDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ScooterDto> getAvailableScooters() {
        log.info("Fetching available scooters");
        return scooterRepository.findByStatus(ScooterStatus.AVAILABLE).stream()
                .map(this::mapToDto)
                .toList();
    }

    @Transactional
    public ScooterDto updateStatus(Long id, ScooterStatus status) {
        log.info("Updating scooter {} status to {}", id, status);
        Scooter scooter = scooterRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Scooter not found with id: " + id));
        
        scooter.setStatus(status);
        Scooter updated = scooterRepository.save(scooter);
        log.info("Scooter {} status updated successfully", id);
        
        return mapToDto(updated);
    }

    @Transactional
    public ScooterDto createScooter(String model, Integer batteryLevel) {
        log.info("Creating new scooter: {}", model);
        Scooter scooter = Scooter.builder()
                .model(model)
                .batteryLevel(batteryLevel)
                .status(ScooterStatus.AVAILABLE)
                .build();
        
        Scooter saved = scooterRepository.save(scooter);
        log.info("Scooter created with id: {}", saved.getId());
        return mapToDto(saved);
    }

    private ScooterDto mapToDto(Scooter scooter) {
        return new ScooterDto(
                scooter.getId(),
                scooter.getModel(),
                scooter.getBatteryLevel(),
                scooter.getStatus()
        );
    }
}

