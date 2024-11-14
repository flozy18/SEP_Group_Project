package com.example.backend.activity.entities;

import com.example.backend.activity.entities.enums.ActivityType;
import com.example.backend.user.entities.RegularUser;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class Activity {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    private String name;
    @Enumerated(EnumType.STRING)
    private ActivityType type;
    private boolean visibility;

    //khady: die gpxpoints brauchen hier nicht abgespeichert zu werden sondern im activity track
//    @OneToMany(mappedBy = "activity", cascade = CascadeType.ALL)
//    private List<GpxPoint> gpxPoints;
    @ManyToOne
    @JoinColumn(name="regular_user_id", referencedColumnName = "id", nullable = false)
    private RegularUser regularUser;
    @OneToOne
    @JoinColumn(name = "activity_track_id", referencedColumnName = "id")
    private ActivityTrack activityTrack; //Liste der Wegpunkte (min. 2) eine Gpx-Datei pro Aktivität

    //fuer statistics
    private long totalDuration;
    private double totalDistance;
    private double totalHeightGain;
    private double avgSpeed;
    private double caloriesBurned;
}
