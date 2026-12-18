
package com.lifelink.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "blood_requests")
public class BloodRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Blood group validation
    @NotBlank(message = "Blood group is required")
    @Pattern(
            regexp = "(?i)A\\+|A-|B\\+|B-|AB\\+|AB-|O\\+|O-",
            message = "Enter a valid blood group"
    )
    private String bloodGroup;

    // City validation
    @NotBlank(message = "City is required")
    @Size(max = 50, message = "City cannot exceed 50 characters")
    private String city;

    // Hospital validation
    @NotBlank(message = "Hospital name is required")
    @Size(max = 100, message = "Hospital name cannot exceed 100 characters")
    private String hospitalName;

    // Units validation
    @Min(value = 1, message = "At least 1 unit is required")
    private int unitsRequired;

    // Default request status
    private String status = "PENDING";

    // Each blood request belongs to one recipient
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User recipient;
}
