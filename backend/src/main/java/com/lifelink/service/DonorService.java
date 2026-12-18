
package com.lifelink.service;

import com.lifelink.dto.DonorSearchResponse;
import com.lifelink.dto.response.DonorResponse;
import com.lifelink.entity.Donor;
import com.lifelink.entity.User;
import com.lifelink.repository.DonorRepository;
import com.lifelink.repository.UserRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DonorService {

    private final DonorRepository donorRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;

    @Value("${app.admin.email:}")
    private String adminEmail;

    public DonorService(
            DonorRepository donorRepository,
            UserRepository userRepository,
            EmailService emailService) {

        this.donorRepository = donorRepository;
        this.userRepository = userRepository;
        this.emailService = emailService;
    }

    // Create donor profile
    public DonorResponse createDonorProfile(
            Donor donor, String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found!"));

        if (donorRepository.findByUser_Email(email).isPresent()) {
            throw new RuntimeException("Donor profile already exists!");
        }

        donor.setUser(user);

        Donor savedDonor = donorRepository.save(donor);

        // Send email notification to admin
        try {
            if (adminEmail != null && !adminEmail.isBlank()) {

                String subject = "New Donor Registered - LifeLink";

                String body =
                        "Hello Admin,\n\n" +
                                "A new donor has registered on LifeLink.\n\n" +
                                "Donor Name: " + user.getName() + "\n" +
                                "Donor Email: " + user.getEmail() + "\n" +
                                "Blood Group: " + savedDonor.getBloodGroup() + "\n" +
                                "City: " + savedDonor.getCity() + "\n" +
                                "Area: " + savedDonor.getArea() + "\n\n" +
                                "Please check the admin dashboard.";

                emailService.sendEmail(
                        adminEmail, subject, body);
            }

        } catch (Exception e) {
            System.out.println(
                    "Admin notification failed: " + e.getMessage());
        }

        return convertToResponse(savedDonor);
    }

    // Get logged-in donor profile
    public DonorResponse getDonorProfile(String email) {

        Donor donor = donorRepository.findByUser_Email(email)
                .orElseThrow(() ->
                        new RuntimeException("Donor profile not found!"));

        return convertToResponse(donor);
    }

    // Search available donors
    public List<DonorSearchResponse> searchDonors(
            String bloodGroup, String city) {

        List<Donor> donors =
                donorRepository.findByBloodGroupAndCityAndAvailableTrue(
                        bloodGroup, city);

        return donors.stream().map(donor -> {

            DonorSearchResponse response = new DonorSearchResponse();

            response.setDonorId(donor.getId());
            response.setName(donor.getUser().getName());
            response.setBloodGroup(donor.getBloodGroup());
            response.setCity(donor.getCity());
            response.setArea(donor.getArea());
            response.setAvailable(donor.isAvailable());

            return response;

        }).toList();
    }

    // Update donor profile
    public DonorResponse updateDonorProfile(
            String email, Donor updatedDonor) {

        Donor donor = donorRepository.findByUser_Email(email)
                .orElseThrow(() ->
                        new RuntimeException("Donor profile not found!"));

        donor.setBloodGroup(updatedDonor.getBloodGroup());
        donor.setCity(updatedDonor.getCity());
        donor.setArea(updatedDonor.getArea());

        Donor savedDonor = donorRepository.save(donor);

        return convertToResponse(savedDonor);
    }

    // Update donor availability
    public DonorResponse updateAvailability(
            String email, boolean available) {

        Donor donor = donorRepository.findByUser_Email(email)
                .orElseThrow(() ->
                        new RuntimeException("Donor profile not found!"));

        donor.setAvailable(available);

        Donor savedDonor = donorRepository.save(donor);

        return convertToResponse(savedDonor);
    }

    // Convert Donor entity into DonorResponse DTO
    private DonorResponse convertToResponse(Donor donor) {

        DonorResponse response = new DonorResponse();

        response.setId(donor.getId());
        response.setName(donor.getUser().getName());
        response.setBloodGroup(donor.getBloodGroup());
        response.setCity(donor.getCity());
        response.setArea(donor.getArea());
        response.setAvailable(donor.isAvailable());

        return response;
    }
}
