package com.example.backend.user.controllers;

import com.example.backend.activity.dto.ActivityStatsResponse;
import com.example.backend.user.dto.LeaderboardResponse;
import com.example.backend.user.dto.UserProfileResponse;
import com.example.backend.user.dto.UserProfileSimpleResponse;
import com.example.backend.user.services.UserProfileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user")
@CrossOrigin(origins ="http://localhost:4200")
public class UserProfileController {
    private final UserProfileService userProfileService;

    @Autowired
    public UserProfileController(UserProfileService userProfileService) {
        this.userProfileService = userProfileService;
    }

    //user nach ID suchen
    @GetMapping("/profile/{userId}")
    public ResponseEntity<UserProfileResponse> getUserProfileById(@PathVariable Long userId) {
        try {
            UserProfileResponse userProfileResponse = userProfileService.getUserProfileByUserId(userId);
            return ResponseEntity.ok(userProfileResponse);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/profile/{userId}/currentUser/{currentUserId}")
    public ResponseEntity<UserProfileResponse> getUserDetailsForCurrentUser(@PathVariable Long userId, @PathVariable Long currentUserId) {
        try {
            UserProfileResponse userProfileResponse = userProfileService.getUserDetailsForCurrentUser(userId, currentUserId);
            return ResponseEntity.ok(userProfileResponse);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.notFound().build();
        }
    }

    //user nach namen suchen
    @GetMapping("/profile/search/{username}")
    public ResponseEntity<List<UserProfileSimpleResponse>> searchUserProfiles(@PathVariable String username) {
        try {
            List<UserProfileSimpleResponse> users = userProfileService.findUsersByUsername(username);
            return ResponseEntity.ok(users);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    //liste von nutzern zurückgeben (übersicht)
    @GetMapping("/profile/search")
    public ResponseEntity<List<UserProfileSimpleResponse>> getAllUserProfiles() {
        try {
            List<UserProfileSimpleResponse> userProfileSimpleResponse = userProfileService.getAllUserProfile();
            return ResponseEntity.ok(userProfileSimpleResponse);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    //(obsolet) bekomme alle profile mit dem namen zurück
    @GetMapping("/profile/completeSearch")
    public ResponseEntity<List<UserProfileResponse>> searchCompleteUserProfiles(@RequestParam String username) {
        try {
            List<UserProfileResponse> users = userProfileService.findCompleteUserProfilesByUsername(username);
            return ResponseEntity.ok(users);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    //leaderboard aufrufen
    @GetMapping("/profile/leaderboard")
    public ResponseEntity<List<LeaderboardResponse>> getLeaderboard() {
        try {
            List<LeaderboardResponse> leaderboard = userProfileService.getLeaderboard();
            return ResponseEntity.ok(leaderboard);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    //activities nach name suchen/filtern
    @GetMapping("/profile/{userId}/findActivity/{activityName}")
    public ResponseEntity<List<ActivityStatsResponse>> findActivitiesByName(@PathVariable String userId,
                                                                            @PathVariable String activityName) {
        try {
            List<ActivityStatsResponse> activityStats = userProfileService.findActivityByActivityName(userId, activityName);
            return ResponseEntity.ok(activityStats);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}