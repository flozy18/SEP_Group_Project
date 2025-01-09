package com.example.backend.user.services;

import com.example.backend.activity.dto.ActivityStatsResponse;
import com.example.backend.activity.dto.ActivitySummaryResponse;
import com.example.backend.activity.entities.Activity;
import com.example.backend.activity.entities.ActivitySummary;
import com.example.backend.activity.entities.enums.ActivityType;
import com.example.backend.activity.repositories.ActivityRepository;
import com.example.backend.activity.services.ActivitySummaryService;
import com.example.backend.user.dto.*;
import com.example.backend.user.entities.Achievement;
import com.example.backend.user.entities.UserProfile;
import com.example.backend.user.entities.enums.Role;
import com.example.backend.user.repositories.AchievementRepository;
import com.example.backend.user.repositories.UserProfileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class UserProfileService {

    private final UserProfileRepository userProfileRepository;
    private final ActivitySummaryService activitySummaryService;
    private final ActivityRepository activityRepository;
    private final AchievementRepository achievementRepository;

    @Autowired
    public UserProfileService(UserProfileRepository userProfileRepository, ActivitySummaryService activitySummaryService, ActivityRepository activityRepository, AchievementRepository achievementRepository) {
        this.userProfileRepository = userProfileRepository;
        this.activitySummaryService = activitySummaryService;
        this.activityRepository = activityRepository;
        this.achievementRepository = achievementRepository;
    }

    @Transactional
    //der user klickt auf sein eigenes profil z.b.
    public UserProfileResponse getUserProfileByUserId(Long userId) {
        UserProfile userProfile = userProfileRepository.findByUserId(userId);

        if (userProfile == null) {
            throw new RuntimeException("User profile not found with id: " + userId);
        }

        // check für regular user
        // activity summary beziehung setzen
        if (userProfile.getRole() == Role.REGULAR) {
            ActivitySummary activitySummary = activitySummaryService.getActivitySummaryForUser(userId);
            userProfile.setActivitySummary(activitySummary);
            userProfileRepository.save(userProfile);
        }

        List<Activity> activities = activityRepository.getActivitiesByRegularUserId(userProfile.getUserAccount().getId());

        //builder pattern für UserProfileResponse, der die eigenschaften in den anderen response setzt
        //mapping von userprofile in response dto z.B.
        return UserProfileResponse.builder()
                .userInfoResponse(mapToUserInfoResponse(userProfile))
                .activitySummaryResponse(mapToActivitySummaryResponse(userProfile.getActivitySummary()))
                .activityStatisticsResponse(mapToActivityStatisticsResponse(activities))
                .build();
    }

    //WICHTIG so wie es programmiert ist, muss das UserProfile IMMER über die ID aufgerufen werden
    // nicht über den username oder so
    //heißt erst findUsersByUsername, DANN getUserProfileByID oder auch nur getUserProfileByID
    // der user sucht nach anderen benutzerprofilen
    //mapping von userAccount in response dto
    //stream von userprofiles in liste collecten
    //kein builder pattern nur einfache instanzierung
    public List<UserProfileSimpleResponse> findUsersByUsername(String username) {
        return userProfileRepository.findUserProfilesByUsernameContainingIgnoreCase(username)
                .stream()
                .map(userAccount -> {
                    UserProfileSimpleResponse response = new UserProfileSimpleResponse();
                    response.setId(userAccount.getId());
                    response.setUsername(userAccount.getUsername());
                    return response;
                })
                .collect(Collectors.toList());
    }

    //userprofile infos werden mit builder pattern nach UserInfoResponse (dto) gemappt
    private UserInfoResponse mapToUserInfoResponse(UserProfile userProfile) {
        // Basis-Informationen für alle User
        UserInfoResponse.UserInfoResponseBuilder builder = UserInfoResponse.builder()
                .username(userProfile.getUsername())
                .email(userProfile.getEmail())
                .role(userProfile.getRole())
                .firstName(userProfile.getFirstName())
                .lastName(userProfile.getLastName());

        // Profilbild hinzufügen (falls vorhanden) und Profilbild in Base64 konvertieren
        if (userProfile.getUserAccount().getProfilePicture() != null) {
            String profilePictureBase64 = Base64.getEncoder().encodeToString(userProfile.getUserAccount().getProfilePicture());

            // Füge das Bild-Präfix hinzu
            String imageBase64WithPrefix = "data:image/jpeg;base64," + profilePictureBase64;

            builder.profilePicture(imageBase64WithPrefix);

        }

        // Zusätzliche Informationen nur für REGULAR_USER
        if (userProfile.getRole() == Role.REGULAR) {
            builder
                    .height(userProfile.getHeight())
                    .weight(userProfile.getWeight())
                    .gender(userProfile.getGender())
                    .birthday(userProfile.getBirthday());
        }

        return builder.build();
    }

    //activity summary wird mit builder pattern nach UserInfoResponse (dto) gemappt
    private ActivitySummaryResponse mapToActivitySummaryResponse(ActivitySummary summary) {

        if (summary == null) {
            return null;
        }

        return ActivitySummaryResponse.builder()
                .totalActivities(summary.getTotalActivities())
                .totalDuration(summary.getTotalDuration())
                .totalDistance(summary.getTotalDistance())
                .averageSpeed(summary.getAverageSpeed())
                .totalCalories(summary.getTotalCalories())
                .totalElevation(summary.getTotalElevation())
                .maxAverageSpeed(summary.getMaxAverageSpeed())
                .build();
    }

    private List<ActivityStatsResponse> mapToActivityStatisticsResponse(List<Activity> activities) {
        // Hole alle Aktivitäten für den User
        // Mapping zu DTOs
        return activities.stream()
                .map(activity -> ActivityStatsResponse.builder()
                        .id(activity.getId())
                        .activityName(activity.getName())
                        .activityType(activity.getType())
                        .activityVisibility(activity.isVisibility())
                        .activityDate(activity.getDate())
                        .totalDuration(activity.getTotalDuration())
                        .totalDistance(activity.getTotalDistance())
                        .totalHeightGain(activity.getTotalHeightGain())
                        .avgSpeed(activity.getAvgSpeed())
                        .caloriesBurned(activity.getCaloriesBurned())
                        .build())
                .collect(Collectors.toList());
    }

    //alle userprofile komplett anzeigen, die dem username entsprechen (obsolet)
    //builder pattern für UserProfileResponse, der die eigenschaften in den anderen response setzt
    //mapping von userprofile in response dto z.B.
    //stream von userprofiles in liste collecten
    @Transactional
    public List<UserProfileResponse> findCompleteUserProfilesByUsername(String username) {
        List<UserProfile> userProfiles = userProfileRepository.findUserProfilesByUsernameContainingIgnoreCase(username);

        // Wandle jedes UserProfile in ein UserProfileResponse um
        return userProfiles.stream()
                .map(userProfile -> {
                    // Genau die gleiche Logik wie in getUserProfileByUserId
                    if (userProfile.getRole() == Role.REGULAR) {
                        ActivitySummary activitySummary = activitySummaryService.getActivitySummaryForUser(userProfile.getId());
                        userProfile.setActivitySummary(activitySummary);
                        userProfileRepository.save(userProfile);
                    }

                    List<Activity> activities = activityRepository.getActivitiesByRegularUserId(userProfile.getId());

                    return UserProfileResponse.builder()
                            .userInfoResponse(mapToUserInfoResponse(userProfile))
                            .activitySummaryResponse(mapToActivitySummaryResponse(userProfile.getActivitySummary()))
                            .activityStatisticsResponse(mapToActivityStatisticsResponse(activities))
                            .build();
                })
                .collect(Collectors.toList());
    }

    public List<UserProfileSimpleResponse> getAllUserProfile() {
        List<UserProfile> userProfiles = userProfileRepository.findAll();
        List<UserProfileSimpleResponse> userProfileSimpleResponses = new ArrayList<>();
        userProfiles.forEach(u -> {
            UserProfileSimpleResponse response = new UserProfileSimpleResponse();
            response.setId(u.getId());
            response.setUsername(u.getUsername());
            userProfileSimpleResponses.add(response);
        });
        return userProfileSimpleResponses;
    }

    //das UserProfile muss erstellt, bzw mindestens einmal aufgerufen sein vorher
    //Für jeden Benutzer eine leaderboard-zeile zur leaderboard-liste hinzufügen
    public List<LeaderboardResponse> getLeaderboard() {
        List<UserProfile> userProfiles = userProfileRepository.findAllWithActivitiesAndActivitySummary();
        List<LeaderboardResponse> leaderboardResponses = new ArrayList<>();
            userProfiles.forEach(u -> {
                LeaderboardResponse response = new LeaderboardResponse();
            response.setUsername(u.getUsername());
            response.setTotalActivities(u.getActivitySummary().getTotalActivities());
            response.setTotalDuration(u.getActivitySummary().getTotalDuration()/60);
            response.setTotalDistance(u.getActivitySummary().getTotalDistance()/1000);
            response.setAverageSpeed(u.getActivitySummary().getAverageSpeed());
            response.setTotalCalories(u.getActivitySummary().getTotalCalories());
            response.setTotalElevation(u.getActivitySummary().getTotalElevation());
            response.setMaxAverageSpeed(u.getActivitySummary().getMaxAverageSpeed());
                leaderboardResponses.add(response);
        });
        return leaderboardResponses;
    }


    //für userprofile extra such aufruf: activities nach Name suchen
    public List<ActivityStatsResponse> findActivityByActivityName(String userId, String activityName) {

        /*
        // userprofile für die userId
        UserProfile userProfile = userProfileRepository.findByUserId(userId);

        // check ob userprofile vorhanden
        if (userProfile == null) {
            throw new RuntimeException("User profile not found with id: " + userId);
        }
         */

        List<Activity> activities = activityRepository.findActivityByUserProfileAndNameContainingIgnoreCase(
                userId, activityName);

        // Hole alle gefilterten Aktivitäten für den User
        // Mapping zu DTOs
        return activities.stream()
                .map(activity -> {
                    ActivityStatsResponse response = new ActivityStatsResponse();
                    response.setActivityName(activity.getName());
                    response.setActivityType(activity.getType());
                    response.setActivityVisibility(activity.isVisibility());
                    response.setActivityDate(activity.getDate());
                    response.setTotalDuration(activity.getTotalDuration());
                    response.setTotalDistance(activity.getTotalDistance());
                    response.setTotalHeightGain(activity.getTotalHeightGain());
                    response.setAvgSpeed(activity.getAvgSpeed());
                    response.setCaloriesBurned(activity.getCaloriesBurned());
                    return response;
                })
                .collect(Collectors.toList());
    }


    /// AB HIER ACHIEVEMENTS

    // Neue Methode zum Prüfen und Erstellen von Achievements
    private void checkAndCreateAchievements(UserProfile userProfile, Activity activity) {
        // Achievements für einzelne Aktivitäten prüfen
        checkSingleActivityAchievements(userProfile, activity);

        // Achievements für Gesamtdistanz prüfen
        checkTotalDistanceAchievements(userProfile);
    }

    private void checkSingleActivityAchievements(UserProfile userProfile, Activity activity) {
        double distance = activity.getTotalDistance() / 1000.0; // Konvertierung in km
        ActivityType type = activity.getType();

        switch (type) {
            case WALKING:
                checkAndCreateSingleAchievement(userProfile, type, "2km Walk", "Completed a 2km walk", 2, distance);
                checkAndCreateSingleAchievement(userProfile, type, "5km Walk", "Completed a 5km walk", 5, distance);
                break;
            case RUNNING:
                checkAndCreateSingleAchievement(userProfile, type, "5km Run", "Completed a 5km run", 5, distance);
                checkAndCreateSingleAchievement(userProfile, type, "10km Run", "Completed a 10km run", 10, distance);
                break;
            case HIKING:
                checkAndCreateSingleAchievement(userProfile, type, "10km Hike", "Completed a 10km hike", 10, distance);
                checkAndCreateSingleAchievement(userProfile, type, "20km Hike", "Completed a 20km hike", 20, distance);
                break;
            case CYCLING:
                checkAndCreateSingleAchievement(userProfile, type, "50km Ride", "Completed a 50km ride", 50, distance);
                checkAndCreateSingleAchievement(userProfile, type, "100km Ride", "Completed a 100km ride", 100, distance);
                break;
        }
    }

    private void checkTotalDistanceAchievements(UserProfile userProfile) {
        Map<ActivityType, Double> totalDistances = calculateTotalDistancesByType(userProfile);

        // Prüfe Gesamtdistanz-Achievements für jeden Aktivitätstyp
        totalDistances.forEach((type, distance) -> {
            switch (type) {
                case WALKING:
                    checkAndCreateTotalAchievement(userProfile, type, "100km Total Walking",
                            "Walked a total of 100km", 100, distance);
                    break;
                case RUNNING:
                    checkAndCreateTotalAchievement(userProfile, type, "50km Total Running",
                            "Ran a total of 50km", 50, distance);
                    break;
                case HIKING:
                    checkAndCreateTotalAchievement(userProfile, type, "100km Total Hiking",
                            "Hiked a total of 100km", 100, distance);
                    break;
                case CYCLING:
                    checkAndCreateTotalAchievement(userProfile, type, "500km Total Cycling",
                            "Cycled a total of 500km", 500, distance);
                    break;
            }
        });
    }

    private Map<ActivityType, Double> calculateTotalDistancesByType(UserProfile userProfile) {
        List<Activity> activities = activityRepository.getActivitiesByRegularUserId(userProfile.getUserAccount().getId());

        return activities.stream()
                .collect(Collectors.groupingBy(
                        Activity::getType,
                        Collectors.summingDouble(activity -> activity.getTotalDistance() / 1000.0)
                ));
    }

    private void checkAndCreateSingleAchievement(UserProfile userProfile, ActivityType type,
                                                 String name, String description, double requiredDistance, double actualDistance) {
        if (actualDistance >= requiredDistance &&
                !achievementRepository.existsByUserProfileAndNameAndAchieved(userProfile, name, true)) {

            Achievement achievement = new Achievement();
            achievement.setUserProfile(userProfile);
            achievement.setActivityType(type);
            achievement.setName(name);
            achievement.setDescription(description);
            achievement.setRequiredDistance(requiredDistance);
            achievement.setSingleActivity(true);
            achievement.setAchieved(true);
            achievement.setAchievedDate(LocalDate.now().toString());

            achievementRepository.save(achievement);
        }
    }

    private void checkAndCreateTotalAchievement(UserProfile userProfile, ActivityType type,
                                                String name, String description, double requiredDistance, double totalDistance) {
        if (totalDistance >= requiredDistance &&
                !achievementRepository.existsByUserProfileAndNameAndAchieved(userProfile, name, true)) {

            Achievement achievement = new Achievement();
            achievement.setUserProfile(userProfile);
            achievement.setActivityType(type);
            achievement.setName(name);
            achievement.setDescription(description);
            achievement.setRequiredDistance(requiredDistance);
            achievement.setSingleActivity(false);
            achievement.setAchieved(true);
            achievement.setAchievedDate(LocalDate.now().toString());

            achievementRepository.save(achievement);
        }
    }

    // Mapping-Methode für Achievements
    private List<AchievementsResponse> mapToAchievementsResponse(UserProfile userProfile) {
        return achievementRepository.findByUserProfileAndAchieved(userProfile, true)
                .stream()
                .map(achievement -> AchievementsResponse.builder()
                        .activityType(achievement.getActivityType())
                        .name(achievement.getName())
                        .description(achievement.getDescription())
                        .isAchieved(achievement.isAchieved())
                        .achievedDate(achievement.getAchievedDate())
                        .build())
                .collect(Collectors.toList());
    }

    private List<AchievementsResponse> mapToAchievementsResponse(UserProfile userProfile) {
        return achievementRepository.findByUserProfileAndAchieved(userProfile, true)
                .stream()
                .map(achievement -> AchievementsResponse.builder()
                        .activityType(achievement.getActivityType())
                        .name(achievement.getName())
                        .description(achievement.getDescription())
                        .isAchieved(achievement.isAchieved())
                        .achievedDate(achievement.getAchievedDate())
                        .build())
                .collect(Collectors.toList());
    }


}
