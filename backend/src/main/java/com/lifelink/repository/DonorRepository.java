package com.lifelink.repository;

import com.lifelink.entity.Donor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DonorRepository extends JpaRepository<Donor, Long> {

    // Find donor by user's email
    Optional<Donor> findByUser_Email(String email);

    // Search available donors by blood group and city
    List<Donor> findByBloodGroupAndCityAndAvailableTrue(
            String bloodGroup, String city);
}