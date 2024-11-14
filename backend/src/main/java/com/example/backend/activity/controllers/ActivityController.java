package com.example.backend.activity.controllers;

import com.example.backend.activity.dto.ActivityRequest;
import com.example.backend.activity.dto.ActivityTrackRequest;
import com.example.backend.activity.entities.Activity;
import com.example.backend.activity.entities.ActivityTrack;
import com.example.backend.activity.services.ActivityGpxService;
import com.example.backend.activity.services.ActivityService;
import com.example.backend.activity.services.ActivityStatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/activity")
@CrossOrigin(origins = "http://localhost:4200")
public class ActivityController {

    private final ActivityService activityService;
    private final ActivityGpxService activityGpxService;
    private final ActivityStatisticsService activityStatisticsService;


    @Autowired
    public ActivityController(ActivityService activityService, ActivityGpxService activityGpxService, ActivityStatisticsService activityStatisticsService) {
        this.activityService = activityService;
        this.activityGpxService = activityGpxService;
        this.activityStatisticsService = activityStatisticsService;
    }


    //activity erstellen
    @PostMapping("/create")
    public ResponseEntity<?> createActivity(@RequestBody ActivityRequest activityRequest) {
        try {
            activityService.createActivity(activityRequest);
            return ResponseEntity.ok().body("Aktivitaet wurde erstellt");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }


    // wenn nicht geht, dann @requestparam zu @PathVariable
    //gpx datei hinzufügen zur activity
    //Khady: habe den Endpunkt von gpx zu uploadGpx umbennant und als parameter UploadGpxRequest, der dann die gpx file und die activityId enthält
    @PostMapping("/uploadGpx")
    public ResponseEntity<?> uploadGpx(@RequestBody ActivityTrackRequest activityTrackRequest) {
        try {
            activityGpxService.createTrackFromGpx(activityTrackRequest);
            return ResponseEntity.ok().body("Die Aktivitätsspur wurde hinzugefügt");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }


    //activity nach id suchen
    @GetMapping("/getActivity/{activityId}")
    public ResponseEntity<?> getActivityById(@PathVariable Long activityId) {
        try {
            Activity activity = activityService.findActivityById(activityId);
            return ResponseEntity.ok(activity);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }


    // TEST METHODEN
    //zum Testen des controllers mit GET
    @GetMapping("/test activity")
    public String test() {
        return "activity controller is working!";
    }

}
