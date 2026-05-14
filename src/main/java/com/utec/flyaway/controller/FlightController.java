package com.utec.flyaway.controller;

import com.utec.flyaway.dto.FlightCreateRequest;
import com.utec.flyaway.dto.FlightResponse;
import com.utec.flyaway.dto.IdResponse;
import com.utec.flyaway.service.FlightService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/flights")
public class FlightController {

    private final FlightService flightService;

    public FlightController(FlightService flightService) {
        this.flightService = flightService;
    }

    @PostMapping("/create")
    public ResponseEntity<IdResponse> create(@Valid @RequestBody FlightCreateRequest req) {
        return ResponseEntity.ok(flightService.create(req));
    }

    @GetMapping("/{id}")
    public ResponseEntity<FlightResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(flightService.getById(id));
    }

    @GetMapping("/search")
    public ResponseEntity<List<FlightResponse>> search(
            @RequestParam(name = "flightNumber", required = false) String flightNumber,
            @RequestParam(name = "airline", required = false) String airline) {
        return ResponseEntity.ok(flightService.search(flightNumber, airline));
    }

    // Nice #8: date range search (ISO8601)
    @GetMapping("/search/dates")
    public ResponseEntity<List<FlightResponse>> searchByDates(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        return ResponseEntity.ok(flightService.searchByDateRange(from, to));
    }
}
