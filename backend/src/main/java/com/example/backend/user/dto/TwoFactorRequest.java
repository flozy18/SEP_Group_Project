package com.example.backend.user.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TwoFactorRequest {
    private String username;
    private String securityCode;
    private String superscurityCode;
}
