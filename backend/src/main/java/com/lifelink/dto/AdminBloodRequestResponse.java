package com.lifelink.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AdminBloodRequestResponse {

    private Long requestId;
    private String recipientName;
    private String recipientEmail;
    private String bloodGroup;
    private String city;
    private String hospitalName;
    private int unitsRequired;
    private String status;
}