package com.example.backend.activity.controllers;

import com.example.backend.activity.dto.ActivityRequest;
import com.example.backend.activity.entities.Activity;
import com.example.backend.activity.entities.ActivityTrack;
import com.example.backend.activity.services.ActivityGpxService;
import com.example.backend.activity.services.ActivityService;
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

    @Autowired
    public ActivityController(ActivityService activityService, ActivityGpxService activityGpxService) {
        this.activityService = activityService;
        this.activityGpxService = activityGpxService;
    }

    //activity erstellen
    @PostMapping("/createActivity")
    public ResponseEntity<?> createActivity(@RequestBody ActivityRequest activityRequest, @RequestParam("file") MultipartFile gpxFile) {
        try {
            //gpx konvertieren und activity track obbjekte erstellen
            List<ActivityTrack> activityTracks = activityGpxService.createTrackFromGpx(gpxFile);
            //aktivität erstellen und tracks hinzufügen
            activityService.createActivity(activityRequest, activityTracks);
            return ResponseEntity.ok().body("Aktivität wurde erstellt");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    //activity nach id suchen
    @GetMapping("/getActivity/{id}")
    public ResponseEntity<?> getActivityById(@PathVariable Long id) {
        try {
            Activity activity = activityService.findActivityById(id);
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
