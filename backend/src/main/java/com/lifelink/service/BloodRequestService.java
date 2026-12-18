
package com.lifelink.service;

import com.lifelink.dto.BloodRequestResponse;
import com.lifelink.entity.BloodRequest;
import com.lifelink.entity.User;
import com.lifelink.entity.Donor;
import com.lifelink.repository.BloodRequestRepository;
import com.lifelink.repository.UserRepository;
import com.lifelink.repository.DonorRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class BloodRequestService {

    private final BloodRequestRepository bloodRequestRepository;
    private final UserRepository userRepository;
    private final DonorRepository donorRepository;
    private final EmailService emailService;

    public BloodRequestService(
            BloodRequestRepository bloodRequestRepository,
            UserRepository userRepository,
            DonorRepository donorRepository,
            EmailService emailService) {

        this.bloodRequestRepository = bloodRequestRepository;
        this.userRepository = userRepository;
        this.donorRepository = donorRepository;
        this.emailService = emailService;
    }

    // Create blood request
    @Transactional
    public BloodRequest createBloodRequest(
            BloodRequest bloodRequest, String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found!"));

        // Assign logged-in recipient
        bloodRequest.setRecipient(user);

        // Every new request starts with PENDING status
        bloodRequest.setStatus("PENDING");

        // Save blood request
        BloodRequest savedRequest =
                bloodRequestRepository.save(bloodRequest);

        // Find matching available donors
        List<Donor> matchingDonors =
                donorRepository.findByBloodGroupAndCityAndAvailableTrue(
                        savedRequest.getBloodGroup(),
                        savedRequest.getCity());

        System.out.println("Matching donors found: "
                + matchingDonors.size());

        // Send email to matching donors
        for (Donor donor : matchingDonors) {

            try {
                String donorEmail = donor.getUser().getEmail();

                String subject =
                        "New Blood Donation Request - LifeLink";

                String message =
                        "Hello " + donor.getUser().getName() + ",\n\n" +
                                "A new blood request has been created in your city.\n\n" +
                                "Blood Group: " + savedRequest.getBloodGroup() + "\n" +
                                "City: " + savedRequest.getCity() + "\n" +
                                "Hospital: " + savedRequest.getHospitalName() + "\n" +
                                "Units Required: " + savedRequest.getUnitsRequired() + "\n\n" +
                                "Please log in to your LifeLink account to view the request.\n\n" +
                                "Thank you,\nLifeLink Team";

                emailService.sendEmail(
                        donorEmail, subject, message);

                System.out.println(
                        "Email sent successfully to donor ID: "
                                + donor.getId());

            } catch (Exception e) {

                System.err.println(
                        "Email notification failed for donor ID: "
                                + donor.getId());

                System.err.println(
                        "Error message: " + e.getMessage());

                e.printStackTrace();
            }
        }

        return savedRequest;
    }

    // Get requests created by a particular recipient
    @Transactional(readOnly = true)
    public List<BloodRequestResponse> getMyBloodRequests(String email) {

        List<BloodRequest> requests =
                bloodRequestRepository.findByRecipient_Email(email);

        return requests.stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Get pending requests for donors
    @Transactional(readOnly = true)
    public List<BloodRequestResponse> getPendingBloodRequests() {

        List<BloodRequest> requests =
                bloodRequestRepository.findByStatus("PENDING");

        return requests.stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Convert BloodRequest entity into response DTO
    private BloodRequestResponse convertToResponse(
            BloodRequest request) {

        BloodRequestResponse response =
                new BloodRequestResponse();

        response.setRequestId(request.getId());
        response.setBloodGroup(request.getBloodGroup());
        response.setCity(request.getCity());
        response.setHospitalName(request.getHospitalName());
        response.setUnitsRequired(request.getUnitsRequired());
        response.setStatus(request.getStatus());
        response.setRecipientName(
                request.getRecipient().getName());

        return response;
    }

    // Update blood request status
    @Transactional
    public void updateRequestStatus(
            Long requestId, String status) {

        BloodRequest bloodRequest =
                bloodRequestRepository.findById(requestId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Blood request not found!"));

        if (status == null ||
                !status.trim().equalsIgnoreCase("ACCEPTED")) {

            throw new RuntimeException(
                    "Invalid request status!");
        }

        if (!"PENDING".equalsIgnoreCase(
                bloodRequest.getStatus())) {

            throw new RuntimeException(
                    "Only pending requests can be accepted!");
        }

        bloodRequest.setStatus(
                status.trim().toUpperCase(Locale.ROOT));

        bloodRequestRepository.save(bloodRequest);
    }

    // Cancel blood request
    @Transactional
    public void cancelBloodRequest(
            Long requestId, String email) {

        BloodRequest bloodRequest =
                bloodRequestRepository.findById(requestId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Blood request not found!"));

        // Check request ownership
        if (!bloodRequest.getRecipient()
                .getEmail().equalsIgnoreCase(email)) {

            throw new RuntimeException(
                    "You are not allowed to cancel this request!");
        }

        // Only pending requests can be cancelled
        if (!"PENDING".equalsIgnoreCase(
                bloodRequest.getStatus())) {

            throw new RuntimeException(
                    "Only pending requests can be cancelled!");
        }

        // Change status to CANCELLED
        bloodRequest.setStatus("CANCELLED");

        bloodRequestRepository.save(bloodRequest);
    }
}
