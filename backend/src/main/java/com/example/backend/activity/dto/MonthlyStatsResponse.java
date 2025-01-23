package com.example.backend.activity.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor

//response dto für die monatlichen statistik werte (aktivitätsprotokoll)
public class MonthlyStatsResponse {

    private int activityCount;
    private long totalDuration;
    private double totalDistance;
    private double averageSpeed;
    private double maxSpeed;
    private double caloriesBurned;
    private double elevationGain;

}
