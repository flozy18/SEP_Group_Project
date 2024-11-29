package com.example.backend.activity.services;

import com.example.backend.activity.dto.ActivityRequest;
import com.example.backend.activity.dto.ActivityResponse;
import com.example.backend.activity.entities.Activity;
import com.example.backend.activity.repositories.ActivityRepository;
import com.example.backend.user.entities.RegularUser;
import com.example.backend.user.entities.UserAccount;
import com.example.backend.user.repositories.UserAccountRepository;
import com.example.backend.user.repositories.UserProfileRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
public class ActivityService {

    final UserProfileRepository userProfileRepository;
    private final ActivityRepository activityRepository;
    private final UserAccountRepository userAccountRepository;

    @Autowired
    public ActivityService(ActivityRepository ActivityRepository, UserAccountRepository UserAccountRepository, UserProfileRepository UserProfileRepository) {
        this.activityRepository = ActivityRepository;
        this.userAccountRepository = UserAccountRepository;
        this.userProfileRepository = UserProfileRepository;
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
