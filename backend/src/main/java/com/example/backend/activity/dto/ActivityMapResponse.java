package com.example.backend.activity.dto;

import com.example.backend.activity.entities.enums.ActivityType;
import com.example.backend.gpxPoint.dtos.GpxPointPhotoResponse;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Builder
@Data
public class ActivityMapResponse {

    //liste mit koordinaten und jeweiliger Id
    private List<GpxPointResponse> coordinates;
    private List<GpxPointPhotoResponse> photos;

    //activity-details und statistiken
    private String activityName;
    private ActivityType activityType;
    private long totalDuration;
    private double totalDistance;
    private double totalHeightGain;
    private double avgSpeed;
    private double caloriesBurned;
    private int totalLikes;
}
