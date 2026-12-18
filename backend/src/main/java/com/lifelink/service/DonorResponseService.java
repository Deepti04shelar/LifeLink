
package com.lifelink.service;

import com.lifelink.dto.DonorResponseResponse;
import com.lifelink.entity.Donor;
import com.lifelink.entity.BloodRequest;
import com.lifelink.entity.DonorResponse;
import com.lifelink.repository.DonorResponseRepository;
import com.lifelink.repository.DonorRepository;
import com.lifelink.repository.BloodRequestRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class DonorResponseService {

    private final DonorResponseRepository donorResponseRepository;
    private final DonorRepository donorRepository;
    private final BloodRequestRepository bloodRequestRepository;
    private final BloodRequestService bloodRequestService;
    private final EmailService emailService;

    public DonorResponseService(
            DonorResponseRepository donorResponseRepository,
            DonorRepository donorRepository,
            BloodRequestRepository bloodRequestRepository,
            BloodRequestService bloodRequestService,
            EmailService emailService) {

        this.donorResponseRepository = donorResponseRepository;
        this.donorRepository = donorRepository;
        this.bloodRequestRepository = bloodRequestRepository;
        this.bloodRequestService = bloodRequestService;
        this.emailService = emailService;
    }

    @Transactional
    public DonorResponse saveResponse(
            String email, Long requestId, String status) {

        if (status == null || status.isBlank()) {
            throw new RuntimeException("Response status is required!");
        }

        status = status.trim().toUpperCase(Locale.ROOT);

        if (!status.equals("ACCEPTED") && !status.equals("REJECTED")) {
            throw new RuntimeException(
                    "Invalid response status! Use ACCEPTED or REJECTED.");
        }

        Donor donor = donorRepository.findByUser_Email(email)
                .orElseThrow(() ->
                        new RuntimeException("Donor profile not found!"));

        // Fetch and lock the blood request
        BloodRequest bloodRequest =
                bloodRequestRepository.findByIdForUpdate(requestId)
                        .orElseThrow(() ->
                                new RuntimeException("Blood request not found!"));

        // Check whether the request is still pending
        if (bloodRequest.getStatus() == null ||
                !bloodRequest.getStatus().equalsIgnoreCase("PENDING")) {

            throw new RuntimeException(
                    "Only pending blood requests can receive responses!");
        }

        // Prevent duplicate donor responses
        boolean alreadyResponded =
                donorResponseRepository.existsByDonor_IdAndBloodRequest_Id(
                        donor.getId(), requestId);

        if (alreadyResponded) {
            throw new RuntimeException(
                    "You have already responded to this blood request!");
        }

        // Save donor response
        DonorResponse response = new DonorResponse();
        response.setDonor(donor);
        response.setBloodRequest(bloodRequest);
        response.setStatus(status);

        DonorResponse savedResponse =
                donorResponseRepository.save(response);

        // Update request status when donor accepts
        if (status.equals("ACCEPTED")) {
            bloodRequestService.updateRequestStatus(
                    requestId, "ACCEPTED");
        }

        // Notify recipient through email
        try {
            String recipientEmail =
                    bloodRequest.getRecipient().getEmail();

            String donorName = donor.getUser().getName();

            String subject = "Blood Request Update - LifeLink";

            String body = "Hello,\n\n" +
                    "A donor has responded to your blood request.\n\n" +
                    "Donor Name: " + donorName + "\n" +
                    "Blood Group: " + bloodRequest.getBloodGroup() + "\n" +
                    "City: " + bloodRequest.getCity() + "\n" +
                    "Request ID: " + requestId + "\n" +
                    "Response Status: " + status + "\n\n" +
                    "Thank you for using LifeLink.";

            emailService.sendEmail(
                    recipientEmail, subject, body);

        } catch (Exception e) {
            System.out.println(
                    "Recipient email notification failed: "
                            + e.getMessage());
        }

        return savedResponse;
    }

    @Transactional(readOnly = true)
    public List<DonorResponseResponse> getResponsesByRequestId(
            Long requestId, String email) {

        BloodRequest bloodRequest =
                bloodRequestRepository.findById(requestId)
                        .orElseThrow(() ->
                                new RuntimeException("Blood request not found!"));

        if (bloodRequest.getRecipient() == null ||
                !bloodRequest.getRecipient().getEmail()
                        .equalsIgnoreCase(email)) {

            throw new RuntimeException(
                    "You are not authorized to view these responses!");
        }

        List<DonorResponse> responses =
                donorResponseRepository.findByBloodRequest_Id(requestId);

        return responses.stream().map(response -> {

            DonorResponseResponse dto = new DonorResponseResponse();

            dto.setResponseId(response.getId());
            dto.setDonorId(response.getDonor().getId());
            dto.setDonorName(
                    response.getDonor().getUser().getName());
            dto.setRequestId(
                    response.getBloodRequest().getId());
            dto.setBloodGroup(
                    response.getBloodRequest().getBloodGroup());
            dto.setStatus(response.getStatus());

            return dto;

        }).toList();
    }
}
