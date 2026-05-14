package com.utec.flyaway.service;

import com.utec.flyaway.dto.FlightCreateRequest;
import com.utec.flyaway.dto.FlightResponse;
import com.utec.flyaway.dto.IdResponse;
import com.utec.flyaway.entity.Flight;
import com.utec.flyaway.exception.ApiException;
import com.utec.flyaway.repository.FlightRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class FlightService {

    private final FlightRepository flightRepository;

    public FlightService(FlightRepository flightRepository) {
        this.flightRepository = flightRepository;
    }

    public IdResponse create(FlightCreateRequest req) {
        Flight f = Flight.builder()
                .flightNumber(req.flightNumber())
                .airline(req.airline())
                .origin(req.origin())
                .destination(req.destination())
                .departureTime(req.departureTime())
                .arrivalTime(req.arrivalTime())
                .totalSeats(req.totalSeats())
                .availableSeats(req.totalSeats())
                .build();
        f = flightRepository.save(f);
        return new IdResponse(f.getId());
    }

    public FlightResponse getById(Long id) {
        Flight f = flightRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Flight not found"));
        return FlightResponse.from(f);
    }

    public List<FlightResponse> search(String flightNumber, String airline) {
        return flightRepository
                .findByFlightNumberContainingIgnoreCaseAndAirlineContainingIgnoreCase(
                        flightNumber == null ? "" : flightNumber,
                        airline == null ? "" : airline)
                .stream().map(FlightResponse::from).toList();
    }

    public List<FlightResponse> searchByDateRange(LocalDateTime from, LocalDateTime to) {
        return flightRepository.findByDepartureTimeBetween(from, to)
                .stream().map(FlightResponse::from).toList();
    }
}
