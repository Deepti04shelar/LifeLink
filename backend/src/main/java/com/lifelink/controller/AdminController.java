
package com.lifelink.controller;

import com.lifelink.dto.AdminUserResponse;
import com.lifelink.dto.AdminDonorResponse;
import com.lifelink.dto.AdminBloodRequestResponse;
import com.lifelink.dto.AdminDashboardResponse;

import com.lifelink.service.AdminService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    // Get all users
    @GetMapping("/users")
    public ResponseEntity<List<AdminUserResponse>> getAllUsers() {

        return ResponseEntity.ok(adminService.getAllUsers());
    }

    // Get all donors
    @GetMapping("/donors")
    public ResponseEntity<List<AdminDonorResponse>> getAllDonors() {

        return ResponseEntity.ok(adminService.getAllDonors());
    }

    // Get all blood requests
    @GetMapping("/blood-requests")
    public ResponseEntity<List<AdminBloodRequestResponse>>
    getAllBloodRequests() {

        return ResponseEntity.ok(
                adminService.getAllBloodRequests());
    }

    // Update blood request status
    @PutMapping("/blood-requests/{id}/status")
    public ResponseEntity<AdminBloodRequestResponse>
    updateBloodRequestStatus(
            @PathVariable Long id,
            @RequestParam String status) {

        return ResponseEntity.ok(
                adminService.updateBloodRequestStatus(id, status));
    }

    // Get admin dashboard statistics
    @GetMapping("/dashboard")
    public ResponseEntity<AdminDashboardResponse>
    getDashboardStatistics() {

        return ResponseEntity.ok(
                adminService.getDashboardStatistics());
    }
}
