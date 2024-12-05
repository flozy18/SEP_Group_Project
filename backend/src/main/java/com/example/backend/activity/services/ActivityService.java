package com.example.backend.activity.services;

import com.example.backend.activity.dto.*;
import com.example.backend.activity.entities.Activity;
import com.example.backend.activity.entities.ActivityTrack;
import com.example.backend.activity.entities.GpxPoint;
import com.example.backend.activity.repositories.ActivityRepository;
import com.example.backend.activity.repositories.ActivityTrackRepository;
import com.example.backend.activity.repositories.GpxPointRepository;
import com.example.backend.user.entities.RegularUser;
import com.example.backend.user.entities.UserAccount;
import com.example.backend.user.repositories.UserAccountRepository;
import com.example.backend.user.repositories.UserProfileRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
public class ActivityService {

    final UserProfileRepository userProfileRepository;
    private final ActivityRepository activityRepository;
    private final UserAccountRepository userAccountRepository;
    private final GpxPointRepository gpxPointRepository;

    @Autowired
    public ActivityService(ActivityRepository ActivityRepository, UserAccountRepository UserAccountRepository, UserProfileRepository UserProfileRepository, ActivityTrackRepository activityTrackRepository, GpxPointRepository gpxPointRepository) {
        this.activityRepository = ActivityRepository;
        this.userAccountRepository = UserAccountRepository;
        this.userProfileRepository = UserProfileRepository;
        this.gpxPointRepository = gpxPointRepository;
    }

    //Lydie: Anpassung
    public Long createActivity(ActivityRequest activityRequest) throws Exception {

        //man kann unendlich aktivitäten erstellen auch mit gleichem namen
        //aktivität erstellen
        Activity activity = new Activity();
        activity.setName(activityRequest.getName());
        activity.setType(activityRequest.getType());
        activity.setVisibility(activityRequest.isVisibility());

        // Finde den User, caste user zu regular user und setzt user in activity
        UserAccount userAccount = userAccountRepository.findUserAccountById(activityRequest.getUserId());
        RegularUser regularUser = (RegularUser) userAccount;
        activity.setRegularUser(regularUser);

        //userprofile zu activity hinzufügen
        activity.setUserProfile(userAccount.getUserProfile());

        //Initialisiere statistics variablen
        activity.setTotalDuration(0);
        activity.setTotalDistance(0.0);
        activity.setTotalHeightGain(0.0);
        activity.setAvgSpeed(0.0);
        activity.setCaloriesBurned(0.0);

        // Aktivität speichern und ID zurückgeben
        Activity savedActivity = activityRepository.save(activity);
        return savedActivity.getId();
    }

    //methode um die activitymap response zu erstellen und zurückzugeben
    public ActivityMapResponse getActivityMap(Long activityId) {

        //Aktivität mit id suchen
        Activity activity = activityRepository.findActivityById(activityId);

        // Lade die GPX-Punkte anhand der gpxPoint Liste bzw. des  Activity-Tracks von Activity
        List<GpxPoint> gpxPoints = gpxPointRepository.findAllByActivityId(activityId);

        if (gpxPoints == null || gpxPoints.isEmpty()) {
            throw new IllegalArgumentException("Es wurden keine Gpx points gefunden.");
        }

        // Mappe nur Latitude und Longitude in GpxPointResponse
        List<GpxPointResponse> coords = gpxPoints.stream()
                .map(gpxPoint -> GpxPointResponse.builder()
                        .latitude(gpxPoint.getLatitude())
                        .longitude(gpxPoint.getLongitude())
                        .build())
                .collect(Collectors.toList());

        return ActivityMapResponse.builder()
                .activityName(activity.getName())
                .activityType(activity.getType())
                .totalDuration(activity.getTotalDuration())
                .totalDistance(activity.getTotalDistance())
                .avgSpeed(activity.getAvgSpeed())
                .totalHeightGain(activity.getTotalHeightGain())
                .caloriesBurned(activity.getCaloriesBurned())
                .coordinates(coords)
                .build();
    }

    /*
    //muss noch angepasst werden
    private List<GpxPointResponse> mapCoordinates(List<GpxPoint> coordinates) {
        return coordinates.stream()
                .map(coord -> GpxPointResponse.builder()
                        .latitude(coord.getLatitude())
                        .longitude(coord.getLongitude())
                        .build())
                .collect(Collectors.toList());
    }
     */

    public ActivityElevationResponse getActivityElevationData(Long activityId) {
        Activity activity = activityRepository.findById(activityId)
                .orElseThrow(() -> new RuntimeException("Activity not found with id: " + activityId));

        // Sortiere Koordinaten nach Zeitstempel, um korrekte Reihenfolge zu gewährleisten
        //muss noch angepasst werden  List<GpxPoint> sortedCoordinates = activity.getActivityTracks().getGpxPoints.stream()
        //validierung evtl      .sorted(Comparator.comparing(Coordinate::getTimestamp))
        //liste erstellen  .collect(Collectors.toList());

/*
//anpassen
        List<ElevationPoint> elevationPoints = sortedCoordinates.stream()
                .map(coord -> ElevationPoint.builder()
                        .timestamp(coord.getTimestamp())
                        .elevation(coord.getElevation())
                        .build())
                .collect(Collectors.toList());
 */

        return ActivityElevationResponse.builder()
                .activityName(activity.getName())
                .activityType(activity.getType())
                .totalDuration(activity.getTotalDuration())
                .totalDistance(activity.getTotalDistance())
                .avgSpeed(activity.getAvgSpeed())
                .totalHeightGain(activity.getTotalHeightGain())
                .caloriesBurned(activity.getCaloriesBurned())
               //anpassen .elevationPoints(elevationPoints)
                .build();
    }

    //aktivity nach Name suchen
    //nicht wichtig, nur zum testen ob was gespeichert wird
    public ActivityResponse findActivityByActivityName(String activityName) {
        Activity activity = activityRepository.findActivityByName(activityName);
        ActivityResponse response = new ActivityResponse();
        response.setName(activity.getName());
        response.setVisibility(activity.isVisibility());
        response.setType(activity.getType());
        return response;
    }

    // Aktivität nach ID suchen
    //nicht wichtig, nur zum testen ob was gespeichert wird
    public ActivityResponse findActivityById(Long activityId) throws Exception {
        Activity activity = activityRepository.findById(activityId)
                .orElseThrow(() -> new Exception("Aktivität mit der ID " + activityId + " wurde nicht gefunden"));
        // Beispiel: Füge die Daten der Aktivität in eine Liste
        ActivityResponse response = new ActivityResponse();
        response.setName(activity.getName());
        response.setVisibility(activity.isVisibility());
        response.setType(activity.getType());
        return response;
    }

}
