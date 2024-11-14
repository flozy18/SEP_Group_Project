package com.example.backend.activity.services;

import com.example.backend.activity.entities.GpxPoint;
import com.example.backend.activity.entities.enums.ActivityType;
import io.jenetics.jpx.Length;
import io.jenetics.jpx.WayPoint;
import io.jenetics.jpx.geom.Geoid;
import org.springframework.stereotype.Service;

import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class ActivityStatisticsService {

    //khady: es sind aber immer min. 2 punkte also können es auch mehr sein, deswegen hier vielleicht mit schleifen
    // oderso arbeiten der die activitytrack(Liste dr gpx points) dürchläuft und das für alle punkte zusammen berechnet?
    // und zum schluss muss es noch in der activity gespeichert werden
    // Calculate the distance between two ActivityTrack points using Geoid.WGS84
    public double calculateDistance(GpxPoint point1, GpxPoint point2) {
        WayPoint start = WayPoint.of(point1.getLongitude(), point1.getLatitude());
        WayPoint end = WayPoint.of(point2.getLongitude(), point2.getLatitude());

        // Calculate the distance in meters
        Length distance = Geoid.WGS84.distance(start, end);
        return distance.to(Length.Unit.METER);
    }

    // Calculate the time difference in seconds between two points
    public long calculateTimeDifference(GpxPoint point1, GpxPoint point2) {
        return point1.getTimestamp().until(point2.getTimestamp(), ChronoUnit.SECONDS);
    }

    // Calculate the elevation difference between two points
    public double calculateElevationDifference(GpxPoint point1, GpxPoint point2) {
        return point2.getElevation() - point1.getElevation();
    }

    public ZonedDateTime getActivityTimestamp(List<GpxPoint> gpxPoints) {
        return gpxPoints.getFirst().getTimestamp();
    }

    public double calculateAverageSpeed(double totalDistance, long totalDuration) {
        return (totalDistance / 1000) / (totalDuration / 3600.0);
    }
    public double calculateCaloriesBurned(long totalDuration, double weight, double met) {
        return (totalDuration / 60.0) * (met * 3.5 * weight) / 200.0;
    }

    public double calculateCaloriesBurned(ActivityType activityType, long totalDuration, double weight) {
        double met;

        // Auswahl des MET-Werts basierend auf dem Aktivitätstyp
        switch (activityType) {
            case CYCLING:
                met = 7.5;
                break;
            case WALKING:
                met = 3.0;
                break;
            case HIKING:
                met = 5.3;
                break;
            case RUNNING:
                met = 8.8;
                break;
            default:
                throw new IllegalArgumentException("Unbekannte Aktivität: " + activityType);
        }

        // Berechnung der verbrannten Kalorien
        return (totalDuration / 60.0) * (met * 3.5 * weight) / 200.0;
    }
}

