package com.example.backend.activity.dto;

import com.example.backend.activity.entities.enums.ActivityType;
import lombok.Data;

@Data
public class ActivityRequest {
    private String name;
    private ActivityType type;
    private boolean visibility;
    private Long userId;
}
