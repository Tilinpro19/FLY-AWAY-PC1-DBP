package com.utec.flyaway.dto;

import com.utec.flyaway.entity.Flight;

import java.time.LocalDateTime;

public record FlightResponse(
        Long id,
        String flightNumber,
        String airline,
        String origin,
        String destination,
        LocalDateTime departureTime,
        LocalDateTime arrivalTime,
        Integer totalSeats,
        Integer availableSeats
) {
    public static FlightResponse from(Flight f) {
        return new FlightResponse(f.getId(), f.getFlightNumber(), f.getAirline(),
                f.getOrigin(), f.getDestination(),
                f.getDepartureTime(), f.getArrivalTime(),
                f.getTotalSeats(), f.getAvailableSeats());
    }
}
