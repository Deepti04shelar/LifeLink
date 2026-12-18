
package com.lifelink.repository;

import com.lifelink.entity.DonorResponse;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DonorResponseRepository
        extends JpaRepository<DonorResponse, Long> {

    // Find responses for a particular blood request
    List<DonorResponse> findByBloodRequest_Id(Long requestId);

    // Check whether donor has already responded
    boolean existsByDonor_IdAndBloodRequest_Id(
            Long donorId, Long requestId);
}
