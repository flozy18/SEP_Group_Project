package com.example.backend.activity.services;

import com.example.backend.activity.dto.ActivityRequest;
import com.example.backend.activity.dto.ActivityResponse;
import com.example.backend.activity.entities.Activity;
import com.example.backend.activity.repositories.ActivityRepository;
import com.example.backend.user.entities.RegularUser;
import com.example.backend.user.entities.UserAccount;
import com.example.backend.user.repositories.UserAccountRepository;
import com.example.backend.user.repositories.UserProfileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ActivityService {

    @Autowired
    private final ActivityRepository activityRepository;

    @Autowired
    private final UserAccountRepository userAccountRepository;

    @Autowired final UserProfileRepository userProfileRepository;

    @Autowired
    public ActivityService(ActivityRepository ActivityRepository, UserAccountRepository UserAccountRepository, UserProfileRepository UserProfileRepository) {
        this.activityRepository = ActivityRepository;
        this.userAccountRepository = UserAccountRepository;
        this.userProfileRepository = UserProfileRepository;
    }

    public void createActivity(ActivityRequest activityRequest) throws Exception {
        if (activityRepository.existsByName(activityRequest.getName())) {
            throw new Exception("Aktivität mit dem gleichen Namen existiert bereits.");
        } else {

            //aktivität erstellen
            Activity activity = new Activity();
            activity.setName(activityRequest.getName());
            activity.setType(activityRequest.getType());
            activity.setVisibility(activityRequest.isVisibility());

            // Finde den User, caste user und setzt user in activity
            UserAccount userAccount = userAccountRepository.findUserAccountById(activityRequest.getUserId());
            RegularUser regularUser = (RegularUser) userAccount;
            activity.setRegularUser(regularUser);

            //Initialisiere statistics variablen
            activity.setTotalDuration(0);
            activity.setTotalDistance(0.0);
            activity.setTotalHeightGain(0.0);
            activity.setAvgSpeed(0.0);
            activity.setCaloriesBurned(0.0);
            activityRepository.save(activity);

        }
    }

    public Activity findActivityByActivityName(String activityName) {
        return activityRepository.findActivityByName(activityName);
    }

    public List<Activity> searchActivities(String activityName) {
        return activityRepository.findActivityByNameContainingIgnoreCase(activityName);
    }

    // Aktivität nach ID suchen
    public ActivityResponse findActivityById(Long activityId) throws Exception {
        Activity activity = activityRepository.findById(activityId)
                .orElseThrow(() -> new Exception("Aktivität mit der ID " + activityId + " wurde nicht gefunden"));
        // Beispiel: Füge die Daten der Aktivität in eine Liste
        ActivityResponse dto = new ActivityResponse();
        dto.setName(activity.getName());
        dto.setVisibility(activity.isVisibility());
        dto.setType(activity.getType());
        return dto;
    }

    // Methode zum Abrufen aller Aktivitäten
    public List<Activity> getAllActivities() {
        return activityRepository.findAll();
    }

    // Methode zum Abrufen einer Aktivität nach ID
    public Optional<Activity> getActivityById(Long id) {
        return activityRepository.findById(id);
    }
}
