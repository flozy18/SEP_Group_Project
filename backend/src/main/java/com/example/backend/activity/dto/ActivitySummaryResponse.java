package com.example.backend.activity.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ActivitySummaryResponse {
    private int totalActivities;
    private long totalDuration;
    private double totalDistance;
    private double averageSpeed;
    private double totalCalories;
    private double totalElevation;
    private double maxAverageSpeed;
}
