package com.example.backend.activity;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;


enum Type{
    CYCLING,WALKING,HIKING,RUNNING
}
@Entity
public class Activity {
    @Id
    private long id;
    private String name;
    @OneToMany(mappedBy = "activity",cascade = CascadeType.ALL)
    private Set<ActivityTrack> activityTracks = new HashSet<>();
    @Enumerated(EnumType.STRING)
    private Type type;




    public void setId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }
}
