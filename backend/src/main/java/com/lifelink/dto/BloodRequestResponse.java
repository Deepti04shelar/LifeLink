
package com.lifelink.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class BloodRequestResponse {

    private Long requestId;

    private String bloodGroup;

    private String city;

    private String hospitalName;

    private int unitsRequired;

    private String status;

    private String recipientName;
}
