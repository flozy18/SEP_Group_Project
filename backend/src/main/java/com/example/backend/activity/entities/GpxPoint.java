package com.example.backend.activity.entities;

import jakarta.persistence.*;
import jakarta.xml.bind.annotation.XmlElement;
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
public class GpxPoint {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    private double latitude;
    private double longitude;
    private double elevation; //khady: elevation statt height
    private ZonedDateTime timestamp;

    //khady: Ich würde hier nicht die Activity refernzieren sondern den ActivityTrack, weil das ja nur ein einzelner Punkt auf dem Track ist
    @ManyToOne
    @JoinColumn(name = "activity_track_id", referencedColumnName = "id", nullable = false)
    private ActivityTrack activityTrack;

    //xml tag mapping zu java feld
    @XmlElement(name = "lat")
    public double getLatitude() {
        return latitude;
    }

    @XmlElement(name = "lon")
    public double getLongitude() {
        return longitude;
    }

    @XmlElement(name = "ele")
    public double getElevation() {
        return elevation;
    }

    @XmlElement(name = "time")
    public ZonedDateTime getTimestamp() {
        return timestamp;
    }
}
