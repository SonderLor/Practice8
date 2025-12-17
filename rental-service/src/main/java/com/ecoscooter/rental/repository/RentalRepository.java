package com.ecoscooter.rental.repository;

import com.ecoscooter.rental.entity.Rental;
import com.ecoscooter.rental.entity.Rental.RentalStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RentalRepository extends JpaRepository<Rental, Long> {
    List<Rental> findByUserIdAndStatus(String userId, RentalStatus status);
}

