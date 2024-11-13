package com.example.backend.activity.entities;

import jakarta.persistence.*;
import jakarta.xml.bind.annotation.XmlType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.ZonedDateTime;

@XmlType(propOrder = {"latitude", "longitude", "height", "timestamp"})

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class ActivityTrack {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private double latitude;
    private double longitude;
    private double height;
    private ZonedDateTime timestamp;

    @ManyToOne
    @JoinColumn(name = "activity_id")
    private Activity activity;
}
