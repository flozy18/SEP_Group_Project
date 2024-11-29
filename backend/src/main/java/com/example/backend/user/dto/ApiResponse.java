package com.example.backend.user.dto;

import lombok.Data;

@Data
public class ApiResponse {
    private String message;
    private String status;
    private String userID; // Neue Eigenschaft für die userID

    // Konstruktor
    public ApiResponse(String message, String status, String userID) {
        this.message = message;
        this.status = status;
        this.userID = userID;
    }
}
