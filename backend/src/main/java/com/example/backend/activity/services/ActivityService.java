package com.example.backend.activity.services;

import com.example.backend.activity.dto.ActivityRequest;
import com.example.backend.activity.entities.Activity;
import com.example.backend.activity.entities.ActivityTrack;
import com.example.backend.activity.entities.ActivityTracks;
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

    public void createActivity(ActivityRequest activityRequest, List<ActivityTrack> activityTracks) throws Exception {
        if(activityRepository.existsByName(activityRequest.getName())) {
            throw new Exception("Activity with given name already exists");
        }
        else {
            //aktivität erstellen
            Activity activity = new Activity();
            activity.setName(activityRequest.getName());
            activity.setType(activityRequest.getType());
            activity.setVisibility(activityRequest.isVisibility());

            //activity tracks hinzufügen
            activity.setActivityTracks(activityTracks);

            activityRepository.save(activity);
        }
    }

    public Activity getActivityByName(String activityName) {
        return activityRepository.findActivityByName(activityName);
    }

    public List<Activity> searchActivities(String activityName) {
        return activityRepository.findActivityByNameContainingIgnoreCase(activityName);
    }

    public Activity findActivityById(Long id) {
        return activityRepository.findActivityById(id);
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

