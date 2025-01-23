package com.example.backend.activity.services;

import com.example.backend.activity.dto.*;
import com.example.backend.activity.entities.Activity;
import com.example.backend.activity.entities.GpxPoint;
import com.example.backend.activity.repositories.ActivityRepository;
import com.example.backend.activity.repositories.GpxPointRepository;
import com.example.backend.gpxPoint.dtos.GpxPointPhotoResponse;
import com.example.backend.gpxPoint.entities.GpxPointPhoto;
import com.example.backend.gpxPoint.repositories.GpxPointPhotoRepository;
import com.example.backend.socialFeed.repositories.LikeRepository;
import com.example.backend.socialFeed.services.SocialFeedEntryService;
import com.example.backend.user.entities.RegularUser;
import com.example.backend.user.entities.UserAccount;
import com.example.backend.user.repositories.UserAccountRepository;
import com.example.backend.user.repositories.UserProfileRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Base64;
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
    private final GpxPointPhotoRepository gpxPointPhotoRepository;
    private final SocialFeedEntryService socialFeedEntryService;
    private final LikeRepository likeRepository;

    @Autowired
    public ActivityService(ActivityRepository ActivityRepository, UserAccountRepository UserAccountRepository, UserProfileRepository UserProfileRepository, GpxPointRepository gpxPointRepository, GpxPointPhotoRepository gpxPointPhotoRepository, SocialFeedEntryService socialFeedEntryService, LikeRepository likeRepository) {
        this.activityRepository = ActivityRepository;
        this.userAccountRepository = UserAccountRepository;
        this.userProfileRepository = UserProfileRepository;
        this.gpxPointRepository = gpxPointRepository;
        this.gpxPointPhotoRepository = gpxPointPhotoRepository;
        this.socialFeedEntryService = socialFeedEntryService;
        this.likeRepository = likeRepository;
    }

    //Lydie: Anpassung
    public Long createActivity(ActivityRequest activityRequest) throws Exception {

        //man kann unendlich aktivitäten erstellen auch mit gleichem namen
        //aktivität erstellen
        Activity activity = new Activity();
        activity.setName(activityRequest.getName());
        activity.setType(activityRequest.getType());
        activity.setVisibility(activityRequest.getVisibility());
        activity.setDate(null);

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

        try {
            socialFeedEntryService.createSocialFeedEntry(savedActivity.getId());
        }
        catch(Exception e) {
            System.out.println("ERROR: Für die Aktivität konnte kein SocialFeedEntry erstellt werden.");
        }

        return savedActivity.getId();
    }

    public ActivityElevationResponse getActivityElevation(Long activityId) {
        //Aktivität mit id suchen
        Activity activity = activityRepository.findActivityById(activityId);
        // Lade die GPX-Punkte anhand der gpxPoint Liste bzw. des  Activity-Tracks von Activity
        List<GpxPoint> gpxPoints = gpxPointRepository.findAllByActivityId(activityId);
        if (gpxPoints == null || gpxPoints.isEmpty()) {
            throw new IllegalArgumentException("Es wurden keine Gpx points gefunden.");
        }

        //mappe elevation und Distance in ElevationPointResponse
        List<ElevationPointResponse> elevations = gpxPoints.stream()
                .map(gpxPoint -> ElevationPointResponse.builder()
                        .timestamp(gpxPoint.getTimestamp())
                        .elevation(gpxPoint.getElevation())
                        .build())
                .collect(Collectors.toList());

        int totalLikes = likeRepository.findByActivityId(activityId).size();

        return ActivityElevationResponse.builder()
                .activityName(activity.getName())
                .activityType(activity.getType())
                .totalDuration(activity.getTotalDuration())
                .totalDistance(activity.getTotalDistance())
                .avgSpeed(activity.getAvgSpeed())
                .totalHeightGain(activity.getTotalHeightGain())
                .caloriesBurned(activity.getCaloriesBurned())
                .elevationPoints(elevations)
                .totalLikes(totalLikes)
                .build();
    }

    //methode um die activitymap response zu erstellen und zurückzugeben
    public ActivityMapResponse getActivityMap(Long activityId) {

        //Aktivität mit id suchen
        Activity activity = activityRepository.findActivityById(activityId);

        // Lade die GPX-Punkte anhand der gpxPoint Liste bzw. des  Activity-Tracks von Activity
        List<GpxPoint> gpxPoints = gpxPointRepository.findAllByActivityId(activityId);

        //wenn keine Gpx_Points/aktivitätsspur, für activity, dann gib fehler zurück
        if (gpxPoints == null || gpxPoints.isEmpty()) {
            throw new IllegalArgumentException("Es wurden keine Gpx points gefunden.");
        }

        // Mappe Latitude, Longitude und zugehörige Id in GpxPointResponse
        List<GpxPointResponse> coords = gpxPoints.stream()
                .map(gpxPoint -> GpxPointResponse.builder()
                        .gpxPointId(gpxPoint.getId())
                        .latitude(gpxPoint.getLatitude())
                        .longitude(gpxPoint.getLongitude())
                        .build())
                .collect(Collectors.toList());

        // Lade die GPX-Punkte mit Fotos
        List<GpxPointPhoto> gpxPointsWithPhoto = gpxPointPhotoRepository.findAllByActivityId(activityId);
        List<GpxPointPhotoResponse> photos = null;


        if(gpxPointsWithPhoto != null && gpxPointsWithPhoto.size() > 0){


            // Mappe GPX-Daten in ActivityMapGpxPointResponse
            photos = gpxPointsWithPhoto.stream()
                    .map(gpxPointWithPhoto -> {
                        String photoBase64 = "data:image/jpeg;base64," + Base64.getEncoder().encodeToString(gpxPointWithPhoto.getPhoto());

                        return GpxPointPhotoResponse.builder()
                                .photo(photoBase64)
                                .caption(gpxPointWithPhoto.getCaption())
                                .id(gpxPointWithPhoto.getId())
                                .gpxPointId(gpxPointWithPhoto.getGpxPoint().getId())
                                .build();
                    })
                    .collect(Collectors.toList());
        }

        int totalLikes = likeRepository.findByActivityId(activityId).size();

        //mappe aktiviätsstatistiken in activityMapresponse
        return ActivityMapResponse.builder()
                .activityName(activity.getName())
                .activityType(activity.getType())
                .totalDuration(activity.getTotalDuration())
                .totalDistance(activity.getTotalDistance())
                .avgSpeed(activity.getAvgSpeed())
                .totalHeightGain(activity.getTotalHeightGain())
                .caloriesBurned(activity.getCaloriesBurned())
                .coordinates(coords)
                .photos(photos)
                .totalLikes(totalLikes)
                .build();
    }

    // Aktivität nach ID suchen
    //nicht wichtig, nur zum testen ob was gespeichert wird
    public ActivityResponse findActivityById(Long activityId) throws Exception {
        Activity activity = activityRepository.findById(activityId)
                .orElseThrow(() -> new Exception("Aktivität mit der ID " + activityId + " wurde nicht gefunden"));
        // Beispiel: Füge die Daten der Aktivität in eine Liste
        ActivityResponse response = new ActivityResponse();
        response.setName(activity.getName());
        response.setVisibility(activity.getVisibility());
        response.setType(activity.getType());
        return response;
    }


    //aktivity nach Name suchen
    //nicht wichtig, nur zum testen ob was gespeichert wird
    public ActivityResponse findActivityByActivityName(String activityName) {
        Activity activity = activityRepository.findActivityByName(activityName);
        ActivityResponse response = new ActivityResponse();
        response.setName(activity.getName());
        response.setVisibility(activity.getVisibility());
        response.setType(activity.getType());
        return response;
    }

    /// Aktivitätsprotokoll methoden
    public YearlyActivityStatsResponse getYearlyStatistics(Long userProfileId, int year) {
        //aktivitäten für den user und das jahr laden
        List<Activity> activities = activityRepository.findActivitiesByUserProfileAndYear(userProfileId, year);
        if (activities == null || activities.isEmpty()) {
            throw new IllegalArgumentException("Es wurden keine Aktivitäten für das Jahr " + year + " gefunden.");
        }

        //die monatlichen statistiken initialisieren, objekt erstllen
        List<MonthlyStatsResponse> monthlyStats = initializeMonthlyStats();

        //aktivitäten gruppieren nach monaten und mappen
        activities.stream()
                .collect(Collectors.groupingBy(
                        activity -> activity.getDate().getMonthValue() - 1))
                .forEach((month, monthActivities) -> {
                    monthlyStats.set(month, calculateMonthlyStatistics(monthActivities));
                });

        return YearlyActivityStatsResponse.builder()
                .monthlyStats(monthlyStats)
                .build();
    }

    //monatliche statistiken initialisieren
    private List<MonthlyStatsResponse> initializeMonthlyStats() {
        List<MonthlyStatsResponse> stats = new ArrayList<>();
        for (int i = 0; i < 12; i++) {
            stats.add(MonthlyStatsResponse.builder()
                    .activityCount(0)
                    .totalDuration(0)
                    .totalDistance(0.0)
                    .averageSpeed(0.0)
                    .maxSpeed(0.0)
                    .caloriesBurned(0.0)
                    .elevationGain(0.0)
                    .build());
        }
        return stats;
    }

    //monatliche statistiken berechnen pro wert
    private MonthlyStatsResponse calculateMonthlyStatistics(List<Activity> activities) {
        //gesamtdauer mittels summe der einzeldauern berechnen
        double totalDistance = activities.stream()
                .mapToDouble(Activity::getTotalDistance)
                .sum();

        //gesamtdistanz mittels summe der einzeldistanzen berchnen
        long totalDuration = activities.stream()
                .mapToLong(Activity::getTotalDuration)
                .sum();

        //durchschnitts speed von allen aktivitäten berechnen
        double averageSpeed = activities.stream()
                .mapToDouble(Activity::getAvgSpeed)
                .average()
                .orElse(0.0);

        //maximalen speed von allen aktivitäten berechnen
        double maxSpeed = activities.stream()
                .mapToDouble(Activity::getAvgSpeed)
                .max()
                .orElse(0.0);

        //gesamtanzahl der kalorien von allen aktivitäten berechnen
        double totalCalories = activities.stream()
                .mapToDouble(Activity::getCaloriesBurned)
                .sum();

        //gesamten höhengewinn von allen aktivitäten berechnen
        double totalElevation = activities.stream()
                .mapToDouble(Activity::getTotalHeightGain)
                .sum();

        //MonthlyStatsResponse-objekt mit den berechneten statistiken erstellen
        return MonthlyStatsResponse.builder()
                .activityCount(activities.size())
                .totalDuration(totalDuration)
                .totalDistance(totalDistance)
                .averageSpeed(averageSpeed)
                .maxSpeed(maxSpeed)
                .caloriesBurned(totalCalories)
                .elevationGain(totalElevation)
                .build();
    }
}
