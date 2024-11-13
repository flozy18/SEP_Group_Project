package com.example.backend.activity.services;

import com.example.backend.activity.entities.ActivityTrack;
import io.jenetics.jpx.Length;
import io.jenetics.jpx.WayPoint;
import io.jenetics.jpx.geom.Geoid;
import org.springframework.stereotype.Service;

import java.time.temporal.ChronoUnit;

@Service
public class ActivityStatisticsService {

    // Calculate the distance between two ActivityTrack points using Geoid.WGS84
    public double calculateDistance(ActivityTrack point1, ActivityTrack point2) {
        WayPoint start = WayPoint.of(point1.getLongitude(), point1.getLatitude());
        WayPoint end = WayPoint.of(point2.getLongitude(), point2.getLatitude());

//             Calculate the distance in meters
        Length distance = Geoid.WGS84.distance(start, end);
        return distance.to(Length.Unit.METER);
    }

    // Calculate the time difference in seconds between two points
    public long calculateTimeDifference(ActivityTrack point1, ActivityTrack point2) {
        return point1.getTimestamp().until(point2.getTimestamp(), ChronoUnit.SECONDS);
    }

    // Calculate the elevation difference between two points
    public double calculateElevationDifference(ActivityTrack point1, ActivityTrack point2) {
        return point2.getHeight() - point1.getHeight();
    }
}
