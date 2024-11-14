package com.example.backend.activity.services;

import com.example.backend.activity.dto.ActivityRequest;
import com.example.backend.activity.entities.Activity;
import com.example.backend.activity.repositories.ActivityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ActivityService {

    private final ActivityRepository activityRepository;

    @Autowired
    public ActivityService(ActivityRepository ActivityRepository) {
        this.activityRepository = ActivityRepository;
    }

    public Activity createActivity(ActivityRequest activityRequest) throws Exception {
        if(activityRepository.existsByName(activityRequest.getName())) {
            throw new Exception("Activity with given name already exists");
        }
        else {
            //aktivität erstellen
            Activity activity = new Activity();
            activity.setName(activityRequest.getName());
            activity.setType(activityRequest.getType());
            activity.setVisibility(activityRequest.isVisibility());

            activityRepository.save(activity);
            //khady: ectivity soll fürs frontend zurückgegeben werden
            return activity;
        }
    }

    public Activity getActivityByName(String activityName) {
        return activityRepository.findActivityByName(activityName);
    }

    public List<Activity> searchActivities(String activityName) {
        return activityRepository.findActivityByNameContainingIgnoreCase(activityName);
    }

    // Aktivität nach ID suchen
    public Activity findActivityById(Long id) throws Exception {
        return activityRepository.findById(id)
                .orElseThrow(() -> new Exception("Aktivität mit der ID " + id + " wurde nicht gefunden"));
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
