package com.example.backend.user.dto;

import com.example.backend.activity.entities.enums.ActivityType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AchievementsResponse {

    private ActivityType activityType;
    private String achievementType;  // "SINGLE" oder "TOTAL"
    private double requiredDistance;
    private boolean isAchieved;

}
