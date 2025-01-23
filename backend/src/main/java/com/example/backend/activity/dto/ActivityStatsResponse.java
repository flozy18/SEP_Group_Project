package com.example.backend.activity.dto;

import com.example.backend.activity.entities.enums.ActivityType;
import com.example.backend.activity.entities.enums.ActivityVisibility;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.ZonedDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ActivityStatsResponse {
    private long id;
    private String activityName;
    private ActivityVisibility activityVisibility;
    private ActivityType activityType;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ssXXX")
    private ZonedDateTime activityDate;

    private long totalDuration;
    private double totalDistance;
    private double totalHeightGain;
    private double avgSpeed;
    private double caloriesBurned;
    private int totalLikes;
}



