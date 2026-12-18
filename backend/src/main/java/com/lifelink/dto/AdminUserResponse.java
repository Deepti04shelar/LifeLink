package com.lifelink.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AdminUserResponse {

    private Long id;
    private String name;
    private String email;
    private String role;
}