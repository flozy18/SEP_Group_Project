package com.example.backend.activity.entities;

import com.example.backend.activity.entities.enums.ActivityType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
public class Activity {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    private String name;
    @Setter
    @OneToMany(mappedBy = "activity", cascade = CascadeType.ALL)
    private List<ActivityTrack> activityTracks = new ArrayList<>();
    @Enumerated(EnumType.STRING)
    private ActivityType type;
    private boolean visibility;
}
