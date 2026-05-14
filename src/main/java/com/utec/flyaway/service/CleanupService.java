package com.utec.flyaway.service;

import com.utec.flyaway.repository.BookingRepository;
import com.utec.flyaway.repository.FlightRepository;
import com.utec.flyaway.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CleanupService {

    private final BookingRepository bookingRepository;
    private final FlightRepository flightRepository;
    private final UserRepository userRepository;

    public CleanupService(BookingRepository bookingRepository,
                          FlightRepository flightRepository,
                          UserRepository userRepository) {
        this.bookingRepository = bookingRepository;
        this.flightRepository = flightRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public void cleanup() {
        // FK-safe order: children first, parents last
        bookingRepository.deleteAllInBatch();
        flightRepository.deleteAllInBatch();
        userRepository.deleteAllInBatch();
    }
}
