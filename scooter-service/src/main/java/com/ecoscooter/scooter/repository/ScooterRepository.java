package com.ecoscooter.scooter.repository;

import com.ecoscooter.scooter.entity.Scooter;
import com.ecoscooter.scooter.entity.Scooter.ScooterStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ScooterRepository extends JpaRepository<Scooter, Long> {
    List<Scooter> findByStatus(ScooterStatus status);
}

