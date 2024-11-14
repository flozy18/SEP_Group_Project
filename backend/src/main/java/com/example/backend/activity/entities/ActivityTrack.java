package com.example.backend.activity.entities;

import jakarta.persistence.*;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import lombok.*;

import java.util.List;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@XmlRootElement(name = "gpx")
public class ActivityTrack {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    //khady: wenn ich es richtig verstanden habe ist das die tatsächliche Aktivitätsspur, die die ganzen Punkte enthält
    @OneToMany
    @XmlElement(name = "trkpt")
    private List<GpxPoint> gpxPoints;

    //khady: dementsprechend sollte hier (anstelle der gpxpoint-klasse) die Activity referenziert werden
    @OneToOne(mappedBy = "activityTrack")
    private Activity activity;
}

