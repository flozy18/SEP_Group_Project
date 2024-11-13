package com.example.backend.activity.entities;

import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import lombok.Builder;

import java.util.List;

@Getter
@Setter
@Data
@Builder
@XmlType(propOrder = {"activityTracks"})
@XmlRootElement
public class ActivityTracks {

    private List<ActivityTrack> activityTracks;

    @XmlElement(name = "activityTracks")
    public List<ActivityTrack> getActivityTracks() {
        return activityTracks;
    }

}
