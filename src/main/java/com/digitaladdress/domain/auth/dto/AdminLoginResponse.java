package com.digitaladdress.domain.auth.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AdminLoginResponse {

    private String token;
    private String tokenType;
    private long   expiresIn;   // seconds
    private String email;
    private String fullName;
    private String role;
}
