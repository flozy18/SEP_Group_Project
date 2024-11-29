package com.example.backend.user.dto;

import lombok.Data;

@Data
public class TwoFactorRequest {
    private String username;
    private String securityCode;
}
