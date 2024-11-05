package com.example.backend.activity.entities;

import com.example.backend.activity.entities.enums.ActivityType;
import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
public class Activity {
    @Id
    private long id;
    private String name;
    @OneToMany(mappedBy = "id", cascade = CascadeType.ALL)
    private Set<ActivityTrack> activityTracks = new HashSet<>();
    @Enumerated(EnumType.STRING)
    private ActivityType type;

    public void setId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }
}
