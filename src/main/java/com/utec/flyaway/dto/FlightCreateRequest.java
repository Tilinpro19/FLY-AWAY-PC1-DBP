package com.utec.flyaway.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

public record FlightCreateRequest(
        @NotBlank
        @Pattern(regexp = "^[A-Z0-9]{1,6}$",
                 message = "Flight number must be 1-6 uppercase letters/digits")
        String flightNumber,

        @NotBlank String airline,
        @NotBlank String origin,
        @NotBlank String destination,

        @NotNull
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
        LocalDateTime departureTime,

        @NotNull
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
        LocalDateTime arrivalTime,

        @NotNull @Positive Integer totalSeats
) {
    @AssertTrue(message = "Departure must be before arrival")
    public boolean isDepartureBeforeArrival() {
        return departureTime != null && arrivalTime != null
                && departureTime.isBefore(arrivalTime);
    }
}
