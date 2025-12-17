package com.ecoscooter.scooter.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "scooters")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Scooter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String model;

    @Column(name = "battery_level", nullable = false)
    private Integer batteryLevel;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ScooterStatus status;

    public enum ScooterStatus {
        AVAILABLE,
        RENTED,
        MAINTENANCE
    }
}

