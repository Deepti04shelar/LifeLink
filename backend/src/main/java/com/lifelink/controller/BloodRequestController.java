
package com.lifelink.controller;

import com.lifelink.dto.BloodRequestResponse;
import com.lifelink.entity.BloodRequest;
import com.lifelink.service.BloodRequestService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;

import java.util.List;

@RestController
@RequestMapping("/api/blood-requests")
public class BloodRequestController {

    private final BloodRequestService bloodRequestService;

    public BloodRequestController(
            BloodRequestService bloodRequestService) {

        this.bloodRequestService = bloodRequestService;
    }

    // Create blood request
    @PostMapping
    public ResponseEntity<String> createBloodRequest(
            @Valid @RequestBody BloodRequest bloodRequest,
            Authentication authentication) {

        String email = authentication.getName();

        bloodRequestService.createBloodRequest(
                bloodRequest, email);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body("Blood request created successfully!");
    }

    // Recipient views their own requests
    @GetMapping("/my-requests")
    public ResponseEntity<List<BloodRequestResponse>> getMyBloodRequests(
            Authentication authentication) {

        String email = authentication.getName();

        return ResponseEntity.ok(
                bloodRequestService.getMyBloodRequests(email));
    }

    // Donor views pending requests
    @GetMapping("/pending")
    public ResponseEntity<List<BloodRequestResponse>> getPendingBloodRequests() {

        return ResponseEntity.ok(
                bloodRequestService.getPendingBloodRequests());
    }

    // Recipient cancels their own pending request
    @DeleteMapping("/{requestId}")
    public ResponseEntity<String> cancelBloodRequest(
            @PathVariable Long requestId,
            Authentication authentication) {

        String email = authentication.getName();

        bloodRequestService.cancelBloodRequest(
                requestId, email);

        return ResponseEntity.ok(
                "Blood request cancelled successfully!");
    }
}
