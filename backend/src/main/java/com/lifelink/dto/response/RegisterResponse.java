
package com.lifelink.dto.response;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class RegisterResponse {

    private Long id;
    private String name;
    private String email;
    private String role;

    public RegisterResponse(
            Long id,
            String name,
            String email,
            String role) {

        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
    }
}
