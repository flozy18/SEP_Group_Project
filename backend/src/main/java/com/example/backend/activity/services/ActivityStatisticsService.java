package com.example.backend.activity.services;

import com.example.backend.activity.entities.Activity;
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

    // Calculate the distance between two ActivityTrack points using Geoid.WGS84
    public double calculateDistance(List<GpxPoint> activityTrack, Activity activity) {
        if (activityTrack == null || activityTrack.size() < 2) {
            // Keine Distanz zu berechnen, wenn weniger als 2 Punkte vorhanden sind
            activity.setTotalDistance(0.0);
            return 0.0; // Rückgabe, wenn keine Distanz berechnet werden kann
        } else {
            double totalDistance = 0.0;

            // Schleife durch die Liste, um Entfernungen zwischen aufeinanderfolgenden Punkten zu berechnen
            for (int i = 1; i < activityTrack.size(); i++) {
                GpxPoint point1 = activityTrack.get(i - 1);
                GpxPoint point2 = activityTrack.get(i);

                // Entfernung zwischen zwei Punkten berechnen
                WayPoint start = WayPoint.of(point1.getLatitude(), point1.getLongitude());
                WayPoint end = WayPoint.of(point2.getLatitude(), point2.getLongitude());
                double distance = Geoid.WGS84.distance(start, end).to(Length.Unit.METER);

                totalDistance += distance;
            }

            // Gesamtdistanz in der Activity speichern
            activity.setTotalDistance(totalDistance);
            return totalDistance; // Rückgabe der berechneten Gesamtdistanz
        }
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
