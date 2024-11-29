package com.example.backend.activity.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ActivityStatsResponse {

    private String activityName;
    private long totalDuration;
    private double totalDistance;
    private double totalHeightGain;
    private double avgSpeed;
    private double caloriesBurned;
}

