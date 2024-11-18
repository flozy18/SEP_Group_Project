package com.example.backend.activity.controllers;

import com.example.backend.activity.dto.ActivityRequest;
import com.example.backend.activity.dto.ActivityResponse;
import com.example.backend.activity.entities.Activity;
import com.example.backend.activity.services.ActivityGpxService;
import com.example.backend.activity.services.ActivityService;
import com.example.backend.activity.services.ActivityStatisticsService;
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
    private final ActivityStatisticsService activityStatisticsService;

    @Autowired
    public ActivityController(ActivityService activityService, ActivityGpxService activityGpxService, ActivityStatisticsService activityStatisticsService) {
        this.activityService = activityService;
        this.activityGpxService = activityGpxService;
        this.activityStatisticsService = activityStatisticsService;
    }


    //activity erstellen
    @PostMapping("/create")
    public ResponseEntity<String> createActivity(@RequestBody ActivityRequest activityRequest) {
        try {
            activityService.createActivity(activityRequest);
            return ResponseEntity.ok().body("Aktivitaet wurde erstellt");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    //gpx datei hinzufügen zur activity
    @PostMapping("/uploadGpx")
    public ResponseEntity<String> uploadGpx(@RequestParam Long userId, @RequestParam Long activityId, @RequestParam("gpxTrack") MultipartFile gpxTrack) {
        try {
            activityGpxService.createTrackFromGpx(userId, activityId, gpxTrack);
            return ResponseEntity.ok().body("Die Aktivitätsspur wurde hinzugefügt");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Fehler beim Hochladen der Gpx Datei, Details:" + e.getMessage());
        }
    }

    //statistics hinzufügen zur activity
    //Khady: ich denke dass dieser Endpunkt garnicht nötig ist. die Statistiken sollten am besten direkt berechnet und gespeichert werden,
    // wenn die Gpx-Datei hochgeladen wird also lieber aus dem gpxservice heraus die methode im statisticsservice aufrufen,
    // die dann die ganzen berechnungsmethoden aufruft oderso
//    @PostMapping("/statistics")
//    public ResponseEntity<?> statistics(@RequestParam Long id) {
//        try {
//            // methode anpassen in statisticsservice
//            //  activityStatisticsService.statistics(id);
//        return ResponseEntity.ok().body("Die Aktivitätsstatistiken wurden erstellt");
//        } catch (Exception e) {
//            return ResponseEntity.badRequest().body(e.getMessage());
//        }
//    }

    //activity nach id suchen
    @GetMapping("/getActivity/{activityId}")
    public ResponseEntity<ActivityResponse> getActivityById(@PathVariable Long activityId) {
        try {
            ActivityResponse activityDTO = activityService.findActivityById(activityId);
            return ResponseEntity.ok(activityDTO);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    //activity nach name suchen
    @GetMapping("/getByName")
    public ResponseEntity<Activity> getActivityByName(@RequestParam String activityName) {
        try {
            Activity activity = activityService.findActivityByActivityName(activityName);
            return ResponseEntity.ok(activity);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    // TEST METHODEN
    //zum testen des controllers mit GET
    @GetMapping("/testactivity")
    public String test() {
        return "activity controller is working!";
    }

}
