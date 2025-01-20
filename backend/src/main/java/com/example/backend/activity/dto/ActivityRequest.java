package com.example.backend.activity.dto;

import com.example.backend.activity.entities.enums.ActivityType;
import com.example.backend.activity.entities.enums.ActivityVisibility;
import lombok.Data;

@Data
public class ActivityRequest {
    private String name;
    private ActivityType type;
    private ActivityVisibility visibility;
    private Long userId;
}
