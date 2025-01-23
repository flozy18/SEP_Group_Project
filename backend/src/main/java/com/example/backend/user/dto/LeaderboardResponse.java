package com.example.backend.user.dto;

import lombok.Data;

//gibt das leaderboard zurück
@Data
public class LeaderboardResponse {

    private String username;
    private int totalLikes;

    //zusammenfassung der aktivitäten wie in activitySummary
    private int totalActivities;
    private long totalDuration;
    private double totalDistance;
    private double averageSpeed;
    private double totalCalories;
    private double totalElevation;
    private double maxAverageSpeed;


}
