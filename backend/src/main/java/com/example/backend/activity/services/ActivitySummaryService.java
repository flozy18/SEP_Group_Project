package com.example.backend.activity.services;
import com.example.backend.activity.entities.Activity;
import com.example.backend.activity.entities.ActivitySummary;
import com.example.backend.activity.repositories.ActivityRepository;
import com.example.backend.activity.repositories.ActivitySummaryRepository;
import com.example.backend.user.repositories.UserAccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ActivitySummaryService {

    private final ActivityRepository activityRepository;
    private final ActivitySummaryRepository activitySummaryRepository;

    @Autowired
    public ActivitySummaryService(ActivityRepository activityRepository, ActivitySummaryRepository activitySummaryRepository) {
        this.activityRepository = activityRepository;
        this.activitySummaryRepository = activitySummaryRepository;
    }

    //diese methode soll dann aufgerufen werden wenn nach dem userprofil gefragt wird also im userprofile service
    public ActivitySummary getActivitySummaryForUser(Long userId) {
        List<Activity> activities = activityRepository.getActivitiesByRegularUserId(userId);

        long totalDuration = 0;
        double totalDistance = 0;
        double totalCalories = 0;
        double totalAverageSpeed = 0;

        for (Activity activity : activities) {
            // Berechnungen anpassen und direkt summieren
            totalDuration += activity.getTotalDuration();
            totalDistance += activity.getTotalDistance();
            totalCalories += activity.getCaloriesBurned();
            totalAverageSpeed += activity.getAvgSpeed();
        }

        // Durchschnittsgeschwindigkeit berechnen
        double avgSpeed = activities.isEmpty() ? 0 : totalAverageSpeed / activities.size();

        // Zusammenfassung erstellen und berechnete Werte zuweisen
        ActivitySummary summary = new ActivitySummary();
        summary.setTotalDuration(totalDuration);
        summary.setTotalDistance(totalDistance);
        summary.setAverageSpeed(avgSpeed);
        summary.setTotalCalories(totalCalories);
//        fehlt noch:
//        summary.setTotalActivities();
//        summary.setTotalElevation();
//        summary.setMaxAverageSpeed();
//        summary.setUserProfile(userAccountRepository.findUserAccountById(userId).getUserProfile());

        return activitySummaryRepository.save(summary);
    }

}

