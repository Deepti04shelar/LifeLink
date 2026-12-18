
package com.lifelink.repository;

import com.lifelink.entity.BloodRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;

public interface BloodRequestRepository extends JpaRepository<BloodRequest, Long> {

    List<BloodRequest> findByRecipient_Email(String email);

    List<BloodRequest> findByStatus(String status);

    long countByStatus(String status);

    // Lock a blood request while processing donor acceptance
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM BloodRequest b WHERE b.id = :requestId")
    Optional<BloodRequest> findByIdForUpdate(
            @Param("requestId") Long requestId);
}
