package com.ecoscooter.scooter.controller;

import com.ecoscooter.scooter.dto.ScooterDto;
import com.ecoscooter.scooter.dto.UpdateStatusRequest;
import com.ecoscooter.scooter.service.ScooterService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/scooters")
@RequiredArgsConstructor
public class ScooterController {

    private final ScooterService scooterService;

    @GetMapping("/{id}")
    public ResponseEntity<ScooterDto> getScooter(@PathVariable Long id) {
        log.info("GET /scooters/{}", id);
        ScooterDto scooter = scooterService.getScooter(id);
        return ResponseEntity.ok(scooter);
    }

    @GetMapping
    public ResponseEntity<List<ScooterDto>> getAllScooters() {
        log.info("GET /scooters");
        List<ScooterDto> scooters = scooterService.getAllScooters();
        return ResponseEntity.ok(scooters);
    }

    @GetMapping("/available")
    public ResponseEntity<List<ScooterDto>> getAvailableScooters() {
        log.info("GET /scooters/available");
        List<ScooterDto> scooters = scooterService.getAvailableScooters();
        return ResponseEntity.ok(scooters);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<ScooterDto> updateStatus(
            @PathVariable Long id,
            @RequestBody UpdateStatusRequest request) {
        log.info("PUT /scooters/{}/status to {}", id, request.status());
        ScooterDto updated = scooterService.updateStatus(id, request.status());
        return ResponseEntity.ok(updated);
    }
}

