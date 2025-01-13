package com.example.backend.activity.controllers;

import com.example.backend.activity.dto.*;
import com.example.backend.activity.services.ActivityGpxService;
import com.example.backend.activity.services.ActivityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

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
    @PostMapping("/create")
    public ResponseEntity<?> createActivity(@RequestBody ActivityRequest activityRequest) {
        try {
            Long activityId = activityService.createActivity(activityRequest);
            return ResponseEntity.ok().body(new ApiResponse("Aktivität wurde erstellt", "success", Long.toString(activityId)));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(e.getMessage(), "error", null));
        }
    }

    //gpx datei hinzufügen zur activity und statistics berechnen
    @PostMapping("/uploadGpx")
    public ResponseEntity<?> uploadGpx(@RequestParam Long userId, @RequestParam Long activityId, @RequestParam("gpxTrack") MultipartFile gpxTrack) {
        try {
            activityGpxService.createTrackFromGpx(userId, activityId, gpxTrack);
            return ResponseEntity.ok().body(new ApiResponse("Die Aktivitätsspur wurde hinzugefügt", "success", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(e.getMessage(), "error", null));
        }
    }

    //zeitlich sortierte liste der höhen/zeitstempel zurückgeben
    @GetMapping("/elevation/{activityId}")
    public ResponseEntity<?> getActivityElevation(@PathVariable Long activityId) {
        try {
            ActivityElevationResponse activityElevationResponse = activityService.getActivityElevation(activityId);
            return ResponseEntity.ok(activityElevationResponse);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.notFound().build();
        }
    }

    //activity map inkl. koordinaten zurückgeben
    @GetMapping("/map/{activityId}")
    public ResponseEntity<?> getActivityMap(@PathVariable Long activityId) {
        try {
            ActivityMapResponse activityMapResponse = activityService.getActivityMap(activityId);
            return ResponseEntity.ok(activityMapResponse);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.notFound().build();
        }
    }

    // TEST METHODEN
    //zum testen des controllers mit GET
    @GetMapping("/testactivity")
    public String test() {
        return "activity controller is working!";
    }


    //activity nach id suchen (nur einen kleinen teil)
    @GetMapping("/getActivity/{activityId}")
    public ResponseEntity<ActivityResponse> getActivityById(@PathVariable Long activityId) {
        try {
            ActivityResponse activityDTO = activityService.findActivityById(activityId);
            return ResponseEntity.ok(activityDTO);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }


    //activity nach name suchen (nur einen kleinen teil)
    @GetMapping("/findActivity")
    public ResponseEntity<ActivityResponse> findActivity(@RequestParam String activityName) {
        try {
            ActivityResponse activityDTO2 = activityService.findActivityByActivityName(activityName);
            return ResponseEntity.ok(activityDTO2);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/yearly/{userProfileId}/{year}")
    public ResponseEntity<?> getYearlyStatistics(@PathVariable Long userProfileId, @PathVariable int year) {
        try {
            YearlyActivityStatsResponse yearlyStatistics = activityService.getYearlyStatistics(userProfileId, year);
            return ResponseEntity.ok(yearlyStatistics);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

}
