
package com.lifelink.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class DonorResponseResponse {

    private Long responseId;

    private Long donorId;

    private String donorName;

    private Long requestId;

    private String bloodGroup;

    private String status;
}
