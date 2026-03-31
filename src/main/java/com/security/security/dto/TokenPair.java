package com.security.security.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TokenPair {
    private String username;
    private String role;
    private String accessToken;
    private String refreshToken;
}
