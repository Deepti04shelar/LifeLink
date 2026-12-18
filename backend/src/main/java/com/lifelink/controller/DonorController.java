
package com.lifelink.controller;

import com.lifelink.dto.DonorSearchResponse;
import com.lifelink.dto.response.DonorResponse;
import com.lifelink.entity.Donor;
import com.lifelink.service.DonorService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/donors")
public class DonorController {

    private final DonorService donorService;

    public DonorController(DonorService donorService) {
        this.donorService = donorService;
    }

    // Create donor profile
    @PostMapping("/profile")
    public ResponseEntity<DonorResponse> createDonorProfile(
            @Valid @RequestBody Donor donor,
            Authentication authentication) {

        String email = authentication.getName();

        DonorResponse response =
                donorService.createDonorProfile(donor, email);

        return ResponseEntity.ok(response);
    }

    // Get logged-in donor profile
    @GetMapping("/profile")
    public ResponseEntity<DonorResponse> getDonorProfile(
            Authentication authentication) {

        String email = authentication.getName();

        DonorResponse response =
                donorService.getDonorProfile(email);

        return ResponseEntity.ok(response);
    }

    // Search available donors
    @GetMapping("/search")
    public ResponseEntity<List<DonorSearchResponse>> searchDonors(
            @RequestParam String bloodGroup,
            @RequestParam String city) {

        List<DonorSearchResponse> donors =
                donorService.searchDonors(bloodGroup, city);

        return ResponseEntity.ok(donors);
    }

    // Update donor profile
    @PutMapping("/profile")
    public ResponseEntity<DonorResponse> updateDonorProfile(
            @Valid @RequestBody Donor donor,
            Authentication authentication) {

        String email = authentication.getName();

        DonorResponse updatedDonor =
                donorService.updateDonorProfile(email, donor);

        return ResponseEntity.ok(updatedDonor);
    }

    // Update donor availability
    @PutMapping("/availability")
    public ResponseEntity<DonorResponse> updateAvailability(
            @RequestParam boolean available,
            Authentication authentication) {

        String email = authentication.getName();

        DonorResponse updatedDonor =
                donorService.updateAvailability(email, available);

        return ResponseEntity.ok(updatedDonor);
    }
}
