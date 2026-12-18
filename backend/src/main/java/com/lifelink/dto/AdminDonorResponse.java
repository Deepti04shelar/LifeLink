package com.lifelink.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AdminDonorResponse {

    private Long donorId;
    private String name;
    private String email;
    private String bloodGroup;
    private String city;
    private String area;
    private boolean available;
}