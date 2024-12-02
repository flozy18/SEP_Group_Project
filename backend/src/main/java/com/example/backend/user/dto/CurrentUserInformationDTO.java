package com.example.backend.user.dto;

import lombok.Data;

@Data
public class CurrentUserInformationDTO {
    private String role;
    private Long userId;

    public CurrentUserInformationDTO(Long userId, String role) {
        this.userId = userId;
        this.role = role;
    }
}
