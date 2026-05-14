package com.utec.flyaway.controller;

import com.utec.flyaway.dto.BookingRequest;
import com.utec.flyaway.dto.IdResponse;
import com.utec.flyaway.entity.User;
import com.utec.flyaway.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/flights")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping("/book")
    public ResponseEntity<IdResponse> book(@AuthenticationPrincipal User user,
                                           @Valid @RequestBody BookingRequest req) {
        return ResponseEntity.ok(bookingService.book(user, req.flightId()));
    }
}
