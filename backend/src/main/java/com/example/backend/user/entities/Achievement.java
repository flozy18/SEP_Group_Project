package com.example.backend.user.entities;

import com.example.backend.activity.entities.enums.ActivityType;
import jakarta.persistence.*;

public class Achievement {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_profile_id")
    private UserProfile userProfile;

    @Enumerated(EnumType.STRING)
    private ActivityType activityType;

    private String name;
    private String description;
    private double requiredDistance;
    private boolean isSingleActivity; // true wenn es um eine einzelne Aktivität geht
    private boolean isAchieved;
    private String achievedDate;

}
