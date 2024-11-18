package com.example.backend.activity.services;

import com.example.backend.activity.entities.Activity;
import com.example.backend.activity.entities.ActivitySummary;
import com.example.backend.activity.repositories.ActivityRepository;
import com.example.backend.activity.repositories.ActivitySummaryRepository;
import com.example.backend.user.entities.UserAccount;
import com.example.backend.user.repositories.UserAccountRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ActivitySummaryService {

    private final ActivityRepository activityRepository;
    private final ActivitySummaryRepository activitySummaryRepository;
    private final UserAccountRepository userAccountRepository;

    @Autowired
    public ActivitySummaryService(ActivityRepository activityRepository, ActivitySummaryRepository activitySummaryRepository, UserAccountRepository userAccountRepository) {
        this.activityRepository = activityRepository;
        this.activitySummaryRepository = activitySummaryRepository;
        this.userAccountRepository = userAccountRepository;
    }

    //diese methode soll dann aufgerufen werden wenn nach dem userprofil gefragt wird also im userprofile service

    public ActivitySummary getActivitySummaryForUser(Long userId) {
        List<Activity> activities = activityRepository.getActivitiesByRegularUserId(userId);

        if (activities.isEmpty()) {
            return new ActivitySummary(); // Leere Zusammenfassung zurückgeben
        }

        long totalDuration = activities.stream().mapToLong(Activity::getTotalDuration).sum();
        double totalDistance = activities.stream().mapToDouble(Activity::getTotalDistance).sum();
        double totalCalories = activities.stream().mapToDouble(Activity::getCaloriesBurned).sum();
        double avgSpeed = activities.stream().mapToDouble(Activity::getAvgSpeed).average().orElse(0);
        double maxAverageSpeed = activities.stream().mapToDouble(Activity::getAvgSpeed).max().orElse(0);
        double totalElevation = activities.stream().mapToDouble(Activity::getTotalHeightGain).sum();

        ActivitySummary summary = new ActivitySummary();
        summary.setTotalDuration(totalDuration);
        summary.setTotalDistance(totalDistance);
        summary.setAverageSpeed(avgSpeed);
        summary.setTotalCalories(totalCalories);
        summary.setTotalActivities(activities.size());
        summary.setMaxAverageSpeed(maxAverageSpeed);
        summary.setTotalElevation(totalElevation);

        // Korrekte Verwendung des Repositories
        UserAccount userAccount = userAccountRepository.findUserAccountById(userId);

        if (userAccount == null) {
            throw new EntityNotFoundException("UserAccount not found for userId: " + userId);
        }

        summary.setUserProfile(userAccount.getUserProfile());

        return activitySummaryRepository.save(summary);
    }

}
