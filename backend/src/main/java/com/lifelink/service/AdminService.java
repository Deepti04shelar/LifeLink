
package com.lifelink.service;

import com.lifelink.dto.AdminUserResponse;
import com.lifelink.dto.AdminDonorResponse;
import com.lifelink.dto.AdminBloodRequestResponse;
import com.lifelink.dto.AdminDashboardResponse;

import com.lifelink.entity.BloodRequest;

import com.lifelink.repository.UserRepository;
import com.lifelink.repository.DonorRepository;
import com.lifelink.repository.BloodRequestRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final DonorRepository donorRepository;
    private final BloodRequestRepository bloodRequestRepository;
    private final EmailService emailService;

    public AdminService(
            UserRepository userRepository,
            DonorRepository donorRepository,
            BloodRequestRepository bloodRequestRepository,
            EmailService emailService) {

        this.userRepository = userRepository;
        this.donorRepository = donorRepository;
        this.bloodRequestRepository = bloodRequestRepository;
        this.emailService = emailService;
    }

    // Get all users
    @Transactional(readOnly = true)
    public List<AdminUserResponse> getAllUsers() {

        return userRepository.findAll().stream().map(user -> {

            AdminUserResponse response = new AdminUserResponse();

            response.setId(user.getId());
            response.setName(user.getName());
            response.setEmail(user.getEmail());
            response.setRole(user.getRole());

            return response;

        }).toList();
    }

    // Get all donors
    @Transactional(readOnly = true)
    public List<AdminDonorResponse> getAllDonors() {

        return donorRepository.findAll().stream().map(donor -> {

            AdminDonorResponse response = new AdminDonorResponse();

            response.setDonorId(donor.getId());
            response.setName(donor.getUser().getName());
            response.setEmail(donor.getUser().getEmail());
            response.setBloodGroup(donor.getBloodGroup());
            response.setCity(donor.getCity());
            response.setArea(donor.getArea());
            response.setAvailable(donor.isAvailable());

            return response;

        }).toList();
    }

    // Get all blood requests
    @Transactional(readOnly = true)
    public List<AdminBloodRequestResponse> getAllBloodRequests() {

        return bloodRequestRepository.findAll().stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Update blood request status by admin
    @Transactional
    public AdminBloodRequestResponse updateBloodRequestStatus(
            Long requestId, String status) {

        if (status == null || status.isBlank()) {
            throw new RuntimeException("Status is required!");
        }

        String updatedStatus = status.trim().toUpperCase(Locale.ROOT);

        if (!updatedStatus.equals("ACCEPTED")
                && !updatedStatus.equals("REJECTED")) {

            throw new RuntimeException(
                    "Status must be ACCEPTED or REJECTED!");
        }

        BloodRequest request = bloodRequestRepository.findById(requestId)
                .orElseThrow(() ->
                        new RuntimeException("Blood request not found!"));

        if (!"PENDING".equalsIgnoreCase(request.getStatus())) {
            throw new RuntimeException(
                    "Only pending requests can be updated by admin!");
        }

        request.setStatus(updatedStatus);

        BloodRequest savedRequest =
                bloodRequestRepository.save(request);

        // Send email notification to recipient
        try {
            String recipientEmail =
                    savedRequest.getRecipient().getEmail();

            String subject = "Blood Request Status Updated - LifeLink";

            String body =
                    "Hello " + savedRequest.getRecipient().getName() + ",\n\n" +
                            "Your blood request status has been updated by the admin.\n\n" +
                            "Request ID: " + savedRequest.getId() + "\n" +
                            "Blood Group: " + savedRequest.getBloodGroup() + "\n" +
                            "City: " + savedRequest.getCity() + "\n" +
                            "Updated Status: " + updatedStatus + "\n\n" +
                            "Thank you for using LifeLink.";

            emailService.sendEmail(
                    recipientEmail, subject, body);

        } catch (Exception e) {
            System.out.println(
                    "Admin email notification failed: " + e.getMessage());
        }

        return convertToResponse(savedRequest);
    }

    // Admin dashboard statistics
    @Transactional(readOnly = true)
    public AdminDashboardResponse getDashboardStatistics() {

        AdminDashboardResponse response =
                new AdminDashboardResponse();

        response.setTotalUsers(userRepository.count());

        response.setTotalDonors(donorRepository.count());

        response.setTotalBloodRequests(
                bloodRequestRepository.count());

        response.setPendingRequests(
                bloodRequestRepository.countByStatus("PENDING"));

        response.setAcceptedRequests(
                bloodRequestRepository.countByStatus("ACCEPTED"));

        response.setRejectedRequests(
                bloodRequestRepository.countByStatus("REJECTED"));

        response.setCancelledRequests(
                bloodRequestRepository.countByStatus("CANCELLED"));

        return response;
    }

    // Convert entity into response DTO
    private AdminBloodRequestResponse convertToResponse(
            BloodRequest request) {

        AdminBloodRequestResponse response =
                new AdminBloodRequestResponse();

        response.setRequestId(request.getId());

        response.setRecipientName(
                request.getRecipient().getName());

        response.setRecipientEmail(
                request.getRecipient().getEmail());

        response.setBloodGroup(request.getBloodGroup());

        response.setCity(request.getCity());

        response.setHospitalName(request.getHospitalName());

        response.setUnitsRequired(request.getUnitsRequired());

        response.setStatus(request.getStatus());

        return response;
    }
}
