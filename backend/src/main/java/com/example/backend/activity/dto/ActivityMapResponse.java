package com.example.backend.activity.dto;

import com.example.backend.activity.entities.GpxPoint;
import com.example.backend.activity.entities.enums.ActivityType;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Builder
@Data
public class ActivityMapResponse {

    //fuer die map
    private List<GpxPointResponse> coordinates;

    private String activityName;
    private ActivityType activityType;
    private long totalDuration;
    private double totalDistance;
    private double totalHeightGain;
    private double avgSpeed;
    private double caloriesBurned;
}
