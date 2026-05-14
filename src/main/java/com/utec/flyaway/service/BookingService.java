package com.utec.flyaway.service;

import com.utec.flyaway.dto.IdResponse;
import com.utec.flyaway.entity.Booking;
import com.utec.flyaway.entity.Flight;
import com.utec.flyaway.entity.User;
import com.utec.flyaway.exception.ApiException;
import com.utec.flyaway.repository.BookingRepository;
import com.utec.flyaway.repository.FlightRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final FlightRepository flightRepository;
    private final String emailDir;

    public BookingService(BookingRepository bookingRepository,
                          FlightRepository flightRepository,
                          @Value("${app.booking.email-dir}") String emailDir) {
        this.bookingRepository = bookingRepository;
        this.flightRepository = flightRepository;
        this.emailDir = emailDir;
    }

    @Transactional
    public IdResponse book(User user, Long flightId) {
        Flight flight = flightRepository.findById(flightId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Flight not found"));

        LocalDateTime now = LocalDateTime.now();

        // Nice #9: no past / in-transit flights
        if (!flight.getDepartureTime().isAfter(now)) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Cannot book a flight that is in the past or already in transit");
        }

        // Anti-overbooking
        if (flight.getAvailableSeats() <= 0) {
            throw new ApiException(HttpStatus.CONFLICT, "No seats available");
        }

        // Nice #10: schedule overlap per user
        var conflicts = bookingRepository.findUserConflicts(
                user.getId(), flight.getDepartureTime(), flight.getArrivalTime());
        if (!conflicts.isEmpty()) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "Schedule conflict with another booking");
        }

        flight.setAvailableSeats(flight.getAvailableSeats() - 1);
        flightRepository.save(flight);

        Booking booking = Booking.builder()
                .user(user)
                .flight(flight)
                .bookedAt(now)
                .build();
        booking = bookingRepository.save(booking);

        // Nice #11: confirmation file
        writeConfirmationFile(booking);

        return new IdResponse(booking.getId());
    }

    private void writeConfirmationFile(Booking b) {
        try {
            Path dir = Paths.get(emailDir);
            Files.createDirectories(dir);
            Path file = dir.resolve("flight_booking_email_" + b.getId() + ".txt");
            String content = """
                    Booking Confirmation
                    --------------------
                    Booking ID: %d
                    User: %s
                    Flight: %s (%s)
                    From: %s  To: %s
                    Departure: %s
                    Arrival:   %s
                    """.formatted(
                        b.getId(),
                        b.getUser().getEmail(),
                        b.getFlight().getFlightNumber(),
                        b.getFlight().getAirline(),
                        b.getFlight().getOrigin(),
                        b.getFlight().getDestination(),
                        b.getFlight().getDepartureTime(),
                        b.getFlight().getArrivalTime());
            Files.writeString(file, content);
        } catch (IOException e) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Could not write confirmation file: " + e.getMessage());
        }
    }
}
