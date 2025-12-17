package com.ecoscooter.rental.controller;

import com.ecoscooter.rental.dto.RentalDto;
import com.ecoscooter.rental.dto.StartRentalRequest;
import com.ecoscooter.rental.service.RentalService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/rentals")
@RequiredArgsConstructor
public class RentalController {

    private final RentalService rentalService;

    @PostMapping("/start")
    public ResponseEntity<RentalDto> startRental(@RequestBody StartRentalRequest request) {
        log.info("POST /rentals/start for scooter {} by user {}", 
                request.scooterId(), request.userId());
        RentalDto rental = rentalService.startRental(request.scooterId(), request.userId());
        return ResponseEntity.ok(rental);
    }

    @PostMapping("/{id}/end")
    public ResponseEntity<RentalDto> endRental(@PathVariable Long id) {
        log.info("POST /rentals/{}/end", id);
        RentalDto rental = rentalService.endRental(id);
        return ResponseEntity.ok(rental);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<RentalDto>> getUserActiveRentals(@PathVariable String userId) {
        log.info("GET /rentals/user/{}", userId);
        List<RentalDto> rentals = rentalService.getUserActiveRentals(userId);
        return ResponseEntity.ok(rentals);
    }
}

