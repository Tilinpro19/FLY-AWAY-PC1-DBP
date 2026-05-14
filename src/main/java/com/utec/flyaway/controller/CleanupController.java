package com.utec.flyaway.controller;

import com.utec.flyaway.service.CleanupService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class CleanupController {

    private final CleanupService cleanupService;

    public CleanupController(CleanupService cleanupService) {
        this.cleanupService = cleanupService;
    }

    @DeleteMapping("/cleanup")
    public ResponseEntity<Void> cleanup() {
        cleanupService.cleanup();
        return ResponseEntity.ok().build();
    }
}
