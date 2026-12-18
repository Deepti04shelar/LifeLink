
package com.lifelink.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DonorSearchResponse {

    private Long donorId;
    private String name;
    private String bloodGroup;
    private String city;
    private String area;
    private boolean available;
}
