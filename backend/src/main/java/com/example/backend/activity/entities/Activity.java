package com.example.backend.activity.entities;

import com.example.backend.activity.entities.enums.ActivityType;
import com.example.backend.activity.entities.enums.ActivityVisibility;
import com.example.backend.user.entities.RegularUser;
import com.example.backend.user.entities.UserProfile;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.ZonedDateTime;

@Entity
@Data
@NoArgsConstructor
public class Activity {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    private String name;
    @Enumerated(EnumType.STRING)
    private ActivityType type;
    private ActivityVisibility visibility;

    private ZonedDateTime date;

    //eigentlich überflüssig, aber in vielen code teilen noch vorhanden
    @ManyToOne
    @JoinColumn(name = "regular_user_id", nullable = false)
    private RegularUser regularUser;  // Verknüpft mit RegularUser über die ID

    @ManyToOne
    @JoinColumn(name = "user_profile_id")
    private UserProfile userProfile;

    @OneToOne(mappedBy = "activity", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private ActivityTrack activityTrack;

    //fuer statistics
    private long totalDuration;
    private double totalDistance;
    private double totalHeightGain;
    private double avgSpeed;
    private double caloriesBurned;
}
