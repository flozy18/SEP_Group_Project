package com.example.backend.activity.controllers;

import com.example.backend.activity.dto.ActivityRequest;
import com.example.backend.activity.dto.ActivityResponse;
import com.example.backend.activity.entities.Activity;
import com.example.backend.activity.services.ActivityGpxService;
import com.example.backend.activity.services.ActivityService;
import com.example.backend.activity.services.ActivityStatisticsService;
import com.example.backend.user.controllers.UserAccountController;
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
    public ActivityController(ActivityService activityService, ActivityGpxService activityGpxService, ActivityStatisticsService activityStatisticsService) {
        this.activityService = activityService;
        this.activityGpxService = activityGpxService;
    }


    //activity erstellen
    // Lydie: habs so angepasst, dass mir die Activity Id in der Response für die Weitergabe an Gpx im Frontend zurückgegeben wird
    // hab die korrekte Fehlerbehandlung hier auch wieder über Api Response gemacht
    @PostMapping("/create")
    public ResponseEntity<?> createActivity(@RequestBody ActivityRequest activityRequest) {
        try {
            //activityService.createActivity(activityRequest);
            Long activityId = activityService.createActivity(activityRequest);
            return ResponseEntity.ok().body(new ActivityController.ApiResponse("Aktivität wurde erstellt", "success", Long.toString(activityId)));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ActivityController.ApiResponse(e.getMessage(), "error", null));
        }
    }


    //gpx datei hinzufügen zur activity und statistics berechnen
    @PostMapping("/uploadGpx")
    public ResponseEntity<?> uploadGpx(@RequestParam Long userId, @RequestParam Long activityId, @RequestParam("gpxTrack") MultipartFile gpxTrack) {
        try {
            activityGpxService.createTrackFromGpx(userId, activityId, gpxTrack);
            return ResponseEntity.ok().body(new ActivityController.ApiResponse("Die Aktivitätsspur wurde hinzugefügt", "success", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ActivityController.ApiResponse(e.getMessage(), "error", null));
        }
    }

    // Lydie: Eine einfache Antwortklasse für den Erfolg oder Fehler sonst werden die Fehler im Frontend nicht richtig verarbeitet. Sie müssen im JSON Format ankommen
    public class ApiResponse {
        private String message;
        private String status;
        private String activityId;

        // Konstruktor
        public ApiResponse(String message, String status, String activityId) {
            this.message = message;
            this.status = status;
            this.activityId = activityId;
        }

        // Getter und Setter für message
        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        // Getter und Setter für status
        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public String getActivityId() {
            return activityId;
        }

        public void setActivityId(String activityId) {
            this.activityId = activityId;
        }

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


    // TEST METHODEN
    //zum testen des controllers mit GET
    @GetMapping("/testactivity")
    public String test() {
        return "activity controller is working!";
    }

}
