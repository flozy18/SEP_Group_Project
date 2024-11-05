package com.example.backend.activity.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class ActivityTrack {
    @Id
    private Long id;
}
