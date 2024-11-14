package com.example.backend.activity.services;

import com.example.backend.activity.dto.ActivityTrackRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class ActivityGpxService {

    private final ActivityService activityService;

    public ActivityGpxService(ActivityService activityService) {
        this.activityService = activityService;
    }

    //khady: die methode muss noch implementiert werden
    public void createTrackFromGpx(ActivityTrackRequest activityTrackRequest) {
    }
}

