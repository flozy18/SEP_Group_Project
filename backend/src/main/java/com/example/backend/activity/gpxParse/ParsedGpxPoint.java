package com.example.backend.activity.gpxParse;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.adapters.XmlJavaTypeAdapter;
import lombok.Getter;
import lombok.Setter;

import java.time.ZonedDateTime;

@Getter
@Setter
@XmlAccessorType(XmlAccessType.FIELD)
public class ParsedGpxPoint {

    @XmlAttribute(name = "lat")
    private double latitude;

    @XmlAttribute(name = "lon")
    private double longitude;

    @XmlElement(name = "ele")
    private double elevation;

    @XmlElement(name = "time")
    @XmlJavaTypeAdapter(ZoneDateTimeAdapter.class)
    private ZonedDateTime timestamp;

}
