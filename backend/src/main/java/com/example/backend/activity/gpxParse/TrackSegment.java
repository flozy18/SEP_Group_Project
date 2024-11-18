package com.example.backend.activity.gpxParse;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@XmlAccessorType(XmlAccessType.FIELD)
public class TrackSegment {
    @XmlElement(name = "trkpt", namespace = "http://www.topografix.com/GPX/1/1")
    private List<ParsedGpxPoint> points;
}
