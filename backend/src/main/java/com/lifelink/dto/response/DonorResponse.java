
package com.lifelink.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DonorResponse {

    private Long id;
    private String name;
    private String bloodGroup;
    private String city;
    private String area;
    private boolean available;
}
