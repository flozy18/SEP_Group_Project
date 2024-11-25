package com.example.backend.user.dto;

import lombok.Data;

//gibt ein array von usern aus
@Data
public class UserProfileSimpleResponse {
    private Long id;
    private String username;
}
