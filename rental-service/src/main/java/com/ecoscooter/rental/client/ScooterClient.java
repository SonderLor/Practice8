package com.ecoscooter.rental.client;

import com.ecoscooter.rental.dto.ScooterDto;
import com.ecoscooter.rental.dto.UpdateStatusRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "scooter-service")
public interface ScooterClient {

    @GetMapping("/scooters/{id}")
    ScooterDto getScooter(@PathVariable Long id);

    @PutMapping("/scooters/{id}/status")
    ScooterDto updateStatus(@PathVariable Long id, @RequestBody UpdateStatusRequest request);
}

