package com.example.backend.activity.entities;

import jakarta.persistence.*;
import lombok.*;

import java.time.ZonedDateTime;

//@XmlType(propOrder = {"latitude", "longitude", "elevation", "timestamp"})

@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class GpxPoint {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    private double latitude;
    private double longitude;
    private double elevation;
    private ZonedDateTime timestamp;

    //referenz auf activitytrack
    @ManyToOne(fetch = FetchType.LAZY/*cascade = CascadeType.ALL*/)
    //@JoinColumn(name = "activity_track_id", nullable = false)
    private ActivityTrack activityTrack;

}
