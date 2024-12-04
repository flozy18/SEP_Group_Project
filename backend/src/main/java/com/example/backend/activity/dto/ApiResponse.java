package com.example.backend.activity.dto;

import lombok.Data;

@Data
public class ApiResponse {
    private String message;
    private String status;
    private String activityId;

    // Konstruktor
    public ApiResponse(String message, String status, String activityId) {
        this.message = message;
        this.status = status;
        this.activityId = activityId;
    }
}
