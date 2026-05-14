package com.utec.flyaway.repository;

import com.utec.flyaway.entity.Flight;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface FlightRepository extends JpaRepository<Flight, Long> {

    List<Flight> findByFlightNumberContainingIgnoreCaseAndAirlineContainingIgnoreCase(
            String flightNumber, String airline);

    List<Flight> findByDepartureTimeBetween(LocalDateTime from, LocalDateTime to);
}
