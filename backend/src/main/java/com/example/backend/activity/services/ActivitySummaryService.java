package com.example.backend.activity.services;

import com.example.backend.activity.entities.Activity;
import com.example.backend.activity.entities.ActivitySummary;
import com.example.backend.activity.repositories.ActivityRepository;
import com.example.backend.activity.repositories.ActivitySummaryRepository;
import com.example.backend.user.entities.UserAccount;
import com.example.backend.user.entities.UserProfile;
import com.example.backend.user.repositories.UserAccountRepository;
import com.example.backend.user.repositories.UserProfileRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ActivitySummaryService {

    private final ActivityRepository activityRepository;
    private final ActivitySummaryRepository activitySummaryRepository;
    private final UserAccountRepository userAccountRepository;
    private final UserProfileRepository userProfileRepository;

    @Autowired
    public ActivitySummaryService(ActivityRepository activityRepository, ActivitySummaryRepository activitySummaryRepository, UserAccountRepository userAccountRepository, UserProfileRepository userProfileRepository) {
        this.activityRepository = activityRepository;
        this.activitySummaryRepository = activitySummaryRepository;
        this.userAccountRepository = userAccountRepository;
        this.userProfileRepository = userProfileRepository;
    }

    //gebe genau das summary für den user zurück
    public ActivitySummary getActivitySummaryForUser(Long userId) {
        List<Activity> activities = activityRepository.getActivitiesByRegularUserId(userId);

        // schonmal leeres activitySummary zurückgeben, falls keine activity vorhanden
        if (activities.isEmpty()) {
            return new ActivitySummary();
        }

        //activity summary wird bei jedem aufruf des userprofil berechnet
        ActivitySummary summary = calculateActivitySummary(activities);

        // suche nach userAccount mit userId
        UserAccount userAccount = userAccountRepository.findUserAccountById(userId);
        if (userAccount == null) {
            throw new EntityNotFoundException("UserAccount not found for userId: " + userId);
        }

        // Beziehungen setzen
        UserProfile userProfile = userAccount.getUserProfile();
        summary.setUserProfile(userProfile);

        // Speichern und zurückgeben
        activitySummaryRepository.save(summary);
        userProfile.setActivitySummary(summary);
        userProfileRepository.save(userProfile);

        return summary;
    }

    //berechnet die gesamtstatistiken
    private ActivitySummary calculateActivitySummary(List<Activity> activities) {
        ActivitySummary summary = new ActivitySummary();

        // mappe die werte aus allen aktivitäten und berechne den durchschnitt/maximum/summe
        long totalDuration = activities.stream().mapToLong(Activity::getTotalDuration).sum()/60; //in minuten
        double totalDistance = activities.stream().mapToDouble(Activity::getTotalDistance).sum();
        double totalCalories = activities.stream().mapToDouble(Activity::getCaloriesBurned).sum();
        double avgSpeed = activities.stream().mapToDouble(Activity::getAvgSpeed).average().orElse(0);
        double maxAverageSpeed = activities.stream().mapToDouble(Activity::getAvgSpeed).max().orElse(0);
        double totalElevation = activities.stream().mapToDouble(Activity::getTotalHeightGain).sum();

        //setze die einzelnen werte in die in eine instanz von activitySummary
        summary.setTotalDuration(totalDuration);
        summary.setTotalDistance(totalDistance);
        summary.setAverageSpeed(avgSpeed);
        summary.setTotalCalories(totalCalories);
        summary.setTotalActivities(activities.size());
        summary.setMaxAverageSpeed(maxAverageSpeed);
        summary.setTotalElevation(totalElevation);

        return summary;
    }
}
