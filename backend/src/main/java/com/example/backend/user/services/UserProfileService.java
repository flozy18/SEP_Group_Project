package com.example.backend.user.services;

import com.example.backend.activity.dto.ActivityStatsResponse;
import com.example.backend.activity.dto.ActivitySummaryResponse;
import com.example.backend.activity.entities.Activity;
import com.example.backend.activity.entities.ActivitySummary;
import com.example.backend.activity.entities.enums.ActivityType;
import com.example.backend.activity.entities.enums.ActivityVisibility;
import com.example.backend.activity.repositories.ActivityRepository;
import com.example.backend.activity.services.ActivitySummaryService;
import com.example.backend.socialFeed.repositories.LikeRepository;
import com.example.backend.user.dto.*;
import com.example.backend.user.entities.UserAccount;
import com.example.backend.user.entities.UserProfile;
import com.example.backend.user.entities.enums.Role;
import com.example.backend.user.repositories.UserAccountRepository;
import com.example.backend.user.repositories.UserProfileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserProfileService {

    private final UserProfileRepository userProfileRepository;
    private final ActivitySummaryService activitySummaryService;
    private final ActivityRepository activityRepository;
    private final LikeRepository likeRepository;
    private final UserAccountRepository userAccountRepository;

    @Autowired
    public UserProfileService(UserProfileRepository userProfileRepository, ActivitySummaryService activitySummaryService, ActivityRepository activityRepository, LikeRepository likeRepository, UserAccountRepository userAccountRepository) {
        this.userProfileRepository = userProfileRepository;
        this.activitySummaryService = activitySummaryService;
        this.activityRepository = activityRepository;
        this.likeRepository = likeRepository;
        this.userAccountRepository = userAccountRepository;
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
                .achievementsResponse(calculateAchievements(userProfile.getUserAccount().getId()))
                .build();
    }

    @Transactional
    public UserProfileResponse getUserDetailsForCurrentUser(Long userId, Long currentUserId) {
        UserProfileResponse userProfileResponse = getUserProfileByUserId(userId);
        UserAccount userAccount = userAccountRepository.findUserAccountById(currentUserId);

        if (!userAccount.getRole().equals(Role.ADMIN) && !userId.equals(currentUserId)) {
            userProfileResponse.setActivityStatisticsResponse(
                    userProfileResponse.getActivityStatisticsResponse().stream()
                            .filter(activityStatsResponse -> {
                                if (activityStatsResponse.getActivityVisibility().equals(ActivityVisibility.PRIVATE)) {
                                    return false;
                                } else if (activityStatsResponse.getActivityVisibility().equals(ActivityVisibility.PUBLIC)) {
                                    return true;
                                } else {
                                    return userAccount.getFriends().stream()
                                            .anyMatch(friend -> friend.getId().equals(userId));
                                }
                            }).collect(Collectors.toList())
            );
        }

        return userProfileResponse;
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
                .map(activity -> {
                    int totalLikes = likeRepository.findByActivityId(activity.getId()).size();

                    return ActivityStatsResponse.builder()
                            .id(activity.getId())
                            .activityName(activity.getName())
                            .activityType(activity.getType())
                            .activityVisibility(activity.getVisibility())
                            .activityDate(activity.getDate())
                            .totalDuration(activity.getTotalDuration())
                            .totalDistance(activity.getTotalDistance())
                            .totalHeightGain(activity.getTotalHeightGain())
                            .avgSpeed(activity.getAvgSpeed())
                            .caloriesBurned(activity.getCaloriesBurned())
                            .totalLikes(totalLikes)
                            .build();

                })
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
            int totalLikes = likeRepository.findByUserId(u.getId()).size();
            response.setTotalLikes(totalLikes);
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
                    response.setActivityVisibility(activity.getVisibility());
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

    //Abrufen bzw- berechnen der Achievements
    private List<AchievementsResponse> calculateAchievements(Long userId) {
        List<AchievementsResponse> achievements = new ArrayList<>();

        // Füge alle möglichen Achievements hinzu
        addWalkingAchievements(userId, achievements);
        addRunningAchievements(userId, achievements);
        addHikingAchievements(userId, achievements);
        addCyclingAchievements(userId, achievements);

        return achievements;
    }

    //wandern-achievements zur AchievementsResponse hinzufügen
    private void addWalkingAchievements(Long userId, List<AchievementsResponse> achievements) {
        List<Activity> walkingActivities = activityRepository.findActivitiesByUserIdAndType(userId, ActivityType.WALKING);
        Double totalWalkingDistance = activityRepository.getTotalDistanceByUserIdAndType(userId, ActivityType.WALKING);

        //einzelne aktivitäts-achievements für 2, bzw- 5 km prüfen
        boolean achieved2km = walkingActivities.stream()
                .anyMatch(a -> a.getTotalDistance() >= 2000); // 2km in Metern
        boolean achieved5km = walkingActivities.stream()
                .anyMatch(a -> a.getTotalDistance() >= 5000);

        //und zur liste hinzufügen
        achievements.add(new AchievementsResponse(
                ActivityType.WALKING, "SINGLE", 2.0, achieved2km));
        achievements.add(new AchievementsResponse(
                ActivityType.WALKING, "SINGLE", 5.0, achieved5km));

        //gesamtdistanz achievement für 100 km prüfen und zur liste hinzufügen
        boolean achieved100kmTotal = totalWalkingDistance != null && totalWalkingDistance >= 100000;
        achievements.add(new AchievementsResponse(
                ActivityType.WALKING, "TOTAL", 100.0, achieved100kmTotal));
    }

    private void addRunningAchievements(Long userId, List<AchievementsResponse> achievements) {
        List<Activity> runningActivities = activityRepository.findActivitiesByUserIdAndType(userId, ActivityType.RUNNING);
        Double totalRunningDistance = activityRepository.getTotalDistanceByUserIdAndType(userId, ActivityType.RUNNING);

        boolean achieved5km = runningActivities.stream()
                .anyMatch(a -> a.getTotalDistance() >= 5000);
        boolean achieved10km = runningActivities.stream()
                .anyMatch(a -> a.getTotalDistance() >= 10000);

        achievements.add(new AchievementsResponse(
                ActivityType.RUNNING, "SINGLE", 5.0, achieved5km));
        achievements.add(new AchievementsResponse(
                ActivityType.RUNNING, "SINGLE", 10.0, achieved10km));

        boolean achieved50kmTotal = totalRunningDistance != null && totalRunningDistance >= 50000;
        achievements.add(new AchievementsResponse(
                ActivityType.RUNNING, "TOTAL", 50.0, achieved50kmTotal));
    }

    private void addHikingAchievements(Long userId, List<AchievementsResponse> achievements) {
        List<Activity> hikingActivities = activityRepository.findActivitiesByUserIdAndType(userId, ActivityType.HIKING);
        Double totalHikingDistance = activityRepository.getTotalDistanceByUserIdAndType(userId, ActivityType.HIKING);

        boolean achieved10km = hikingActivities.stream()
                .anyMatch(a -> a.getTotalDistance() >= 10000);
        boolean achieved20km = hikingActivities.stream()
                .anyMatch(a -> a.getTotalDistance() >= 20000);

        achievements.add(new AchievementsResponse(
                ActivityType.HIKING, "SINGLE", 10.0, achieved10km));
        achievements.add(new AchievementsResponse(
                ActivityType.HIKING, "SINGLE", 20.0, achieved20km));

        boolean achieved100kmTotal = totalHikingDistance != null && totalHikingDistance >= 100000;
        achievements.add(new AchievementsResponse(
                ActivityType.HIKING, "TOTAL", 100.0, achieved100kmTotal));
    }

    private void addCyclingAchievements(Long userId, List<AchievementsResponse> achievements) {
        List<Activity> cyclingActivities = activityRepository.findActivitiesByUserIdAndType(userId, ActivityType.CYCLING);
        Double totalCyclingDistance = activityRepository.getTotalDistanceByUserIdAndType(userId, ActivityType.CYCLING);

        boolean achieved50km = cyclingActivities.stream()
                .anyMatch(a -> a.getTotalDistance() >= 50000);
        boolean achieved100km = cyclingActivities.stream()
                .anyMatch(a -> a.getTotalDistance() >= 100000);

        achievements.add(new AchievementsResponse(
                ActivityType.CYCLING, "SINGLE", 50.0, achieved50km));
        achievements.add(new AchievementsResponse(
                ActivityType.CYCLING, "SINGLE", 100.0, achieved100km));

        boolean achieved500kmTotal = totalCyclingDistance != null && totalCyclingDistance >= 500000;
        achievements.add(new AchievementsResponse(
                ActivityType.CYCLING, "TOTAL", 500.0, achieved500kmTotal));
    }

}
