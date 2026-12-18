
package com.lifelink.controller;

import com.lifelink.dto.DonorResponseResponse;
import com.lifelink.service.DonorResponseService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;

import java.util.List;

@RestController
@RequestMapping("/api/donor-responses")
public class DonorResponseController {

    private final DonorResponseService donorResponseService;

    public DonorResponseController(
            DonorResponseService donorResponseService) {

        this.donorResponseService = donorResponseService;
    }

    // Donor accepts or rejects a blood request
    @PostMapping("/{requestId}")
    public ResponseEntity<String> saveResponse(
            @PathVariable Long requestId,
            @RequestParam String status,
            Authentication authentication) {

        String email = authentication.getName();

        donorResponseService.saveResponse(
                email, requestId, status);

        return ResponseEntity.ok(
                "Donor response submitted successfully!");
    }

    // Recipient views responses for their own blood request
    @GetMapping("/request/{requestId}")
    public ResponseEntity<List<DonorResponseResponse>>
    getResponsesByRequestId(
            @PathVariable Long requestId,
            Authentication authentication) {

        String email = authentication.getName();

        return ResponseEntity.ok(
                donorResponseService.getResponsesByRequestId(
                        requestId, email)
        );
    }
}
