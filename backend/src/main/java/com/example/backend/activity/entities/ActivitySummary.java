package com.example.backend.activity.entities;

import com.example.backend.user.entities.UserProfile;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;


@Entity
@Setter
@Getter
public class ActivitySummary {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @OneToOne(mappedBy = "activitySummary")
    private UserProfile userProfile;

    private int totalActivities;
    private long totalDuration;
    private double totalDistance;
    private double averageSpeed;
    private double totalCalories;
    private double totalElevation;
    private double maxAverageSpeed;
}




