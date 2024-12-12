package com.example.backend.activity.services;

import com.example.backend.activity.entities.Activity;
import com.example.backend.activity.entities.ActivityTrack;
import com.example.backend.activity.entities.GpxPoint;
import com.example.backend.activity.entities.enums.ActivityType;
import com.example.backend.activity.repositories.ActivityRepository;
import com.example.backend.activity.repositories.GpxPointRepository;
import io.jenetics.jpx.Length;
import io.jenetics.jpx.WayPoint;
import io.jenetics.jpx.geom.Geoid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Slf4j
@Service
public class ActivityStatisticsService {

    private final GpxPointRepository gpxPointRepository;
    private final ActivityRepository activityRepository;

    public ActivityStatisticsService(GpxPointRepository gpxPointRepository, ActivityRepository activityRepository) {
        this.gpxPointRepository = gpxPointRepository;
        this.activityRepository = activityRepository;
    }

    // Methode, die alle Statistik-Berechnungen ausführt und die Ergebnisse speichert
    public void calculateAndSaveStatistics(Long activityId, ActivityTrack activityTrack, double weight) {

        //daniel: aktivität aus db suchen
        Activity activity = activityRepository.findActivityById(activityId);
        //.orElseThrow(() -> new IllegalArgumentException("Aktivität nicht gefunden"));
        log.debug("Found activity: {}", activity);
        activityTrack.setActivity(activity);

        // Lade die GPX-Punkte anhand des Activity-Tracks
        List<GpxPoint> gpxPoints = gpxPointRepository.findByActivityTrackId(activityTrack.getId());

        if (gpxPoints == null || gpxPoints.isEmpty()) {
            throw new IllegalArgumentException("Keine GPX-Punkte gefunden.");
        }

        double totalDistance = calculateDistance(gpxPoints);
        long totalDuration = calculateTotalDuration(gpxPoints);
        double avgSpeed = calculateAverageSpeed(totalDistance, totalDuration);
        double totalCalories = calculateCaloriesBurned(activity.getType(), totalDuration, weight);
        //@daniel:ich habe hier geändert
        double totalheightGain=calculateElevationDifference(gpxPoints);
        ZonedDateTime date = getStartDate(gpxPoints);

        //@ayham: noch totalHeightGain methode ergänzen, aber nur falls noch zeit
        activity.setTotalDistance(totalDistance);
        activity.setTotalDuration(totalDuration);
        activity.setAvgSpeed(avgSpeed);
        activity.setCaloriesBurned(totalCalories);
        ////@daniel:ich habe hier geändert
        activity.setTotalHeightGain(totalheightGain);
        activity.setDate(date);

        activityRepository.save(activity);
    }

    // Calculate the distance between two ActivityTrack points using Geoid.WGS84
    public double calculateDistance(List<GpxPoint> activityTrack) {
        if (activityTrack == null || activityTrack.size() < 2) {
            return 0.0;
        }

        double totalDistance = 0.0;
        for (int i = 1; i < activityTrack.size(); i++) {
            GpxPoint point1 = activityTrack.get(i - 1);
            GpxPoint point2 = activityTrack.get(i);

            WayPoint start = WayPoint.of(point1.getLatitude(), point1.getLongitude());
            WayPoint end = WayPoint.of(point2.getLatitude(), point2.getLongitude());
            totalDistance += Geoid.WGS84.distance(start, end).to(Length.Unit.METER);
        }

        return totalDistance;
    }

    // Calculate the total duration of an activity track
    public long calculateTotalDuration(List<GpxPoint> activityTrack) {
        ZonedDateTime startTime = activityTrack.get(0).getTimestamp();
        ZonedDateTime endTime = activityTrack.get(activityTrack.size() - 1).getTimestamp();
        return ChronoUnit.SECONDS.between(startTime, endTime);
    }

    public ZonedDateTime getStartDate(List<GpxPoint> activityTrack) {
        return activityTrack.get(0).getTimestamp();
    }

    //Calculate the elevation difference between two points
    public double calculateElevationDifference(List<GpxPoint> activityTrack) {
        double elevationDifference = 0.0;

        for (int i = 1; i < activityTrack.size(); i++) {
            double previousElevation = activityTrack.get(i - 1).getElevation();
            double currentElevation = activityTrack.get(i).getElevation();

            if (currentElevation > previousElevation) {
                elevationDifference += (currentElevation - previousElevation);
            }
        }

        return elevationDifference;
    }


    //
    public ZonedDateTime getActivityTimestamp(List<GpxPoint> gpxPoints) {
        return gpxPoints.getFirst().getTimestamp();
    }

    // Calculate the average speed
    public double calculateAverageSpeed(double totalDistance, long totalDuration) {
        return totalDuration > 0 ? (totalDistance / 1000) / (totalDuration / 3600.0) : 0.0;
    }

    // Calculate the calories burned based on activity type, duration, and weight
    public double calculateCaloriesBurned(ActivityType activityType, long totalDuration, double weight) {
        double met;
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
        return (totalDuration / 60.0) * (met * 3.5 * weight) / 200.0;
    }
}

