package com.example.backend.user.controllers;

import com.example.backend.user.dto.*;
import com.example.backend.user.entities.UserAccount;
import com.example.backend.user.entities.UserProfile;
import com.example.backend.user.services.UserAccountService;
import com.example.backend.user.services.UserProfileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/user")
@CrossOrigin(origins ="http://localhost:4200")
public class UserAccountController {
    private final UserAccountService userAccountService;
    private final UserProfileService userProfileService;

    @Autowired
    public UserAccountController(UserAccountService userAccountService, UserProfileService userProfileService) {
        this.userAccountService = userAccountService;
        this.userProfileService = userProfileService;
    }

    //zum testen des controllers mit GET
    @GetMapping("/test")
    public String test() {
        return "API is working!";
    }

    //user registrieren
    // Lydie: habs so angepasst, dass Profilbild optional hochgeladen werden kann
    @PostMapping(value = "/register", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> registerUser(
            @RequestPart("registrationRequest") RegistrationRequest registrationRequest,
            @RequestPart(value = "profilePicture", required = false) MultipartFile profilePicture) {

        try {
            // Registrierung durchführen
            userAccountService.registerUser(registrationRequest, profilePicture);

            // Erfolgreiche Antwort im JSON-Format
            return ResponseEntity.ok().body(new ApiResponse("Registration successful", "success", null));
        } catch (Exception e) {
            // Fehlerbehandlung, Rückgabe einer fehlerhaften JSON-Antwort
            return ResponseEntity.badRequest().body(new ApiResponse(e.getMessage(), "error", null));
        }
    }

    // Lydie: Eine einfache Antwortklasse für den Erfolg oder Fehler sonst werden die Fehler im Frontend nicht richtig verarbeitet. Sie müssen im JSON Format ankommen
    public class ApiResponse {
        private String message;
        private String status;
        private String userID; // Neue Eigenschaft für die userID

        // Konstruktor
        public ApiResponse(String message, String status, String userID) {
            this.message = message;
            this.status = status;
            this.userID = userID;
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

        // Getter und Setter für userID
        public String getUserID() {
            return userID;
        }

        public void setUserID(String userID) {
            this.userID = userID;
        }
    }




    //user loginUser
    //Lydie: Habe die richtige Art der Fehlerbehandlung für Daniels Login auch implementiert, damit ich weiter arbbeiten kann
    // hab dsa für den userID Storage auch eingefügt
    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@RequestBody LoginRequest loginRequest) {
        try {
           // userAccountService.loginUser(loginRequest);
            Long userID = userAccountService.loginUser(loginRequest);
            return ResponseEntity.ok().body(new ApiResponse("Login successful", "success", Long.toString(userID) ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(e.getMessage(), "error", null));
        }
    }

    //user 2fa eingabe
    @PostMapping("/verify-2fa")
    public ResponseEntity<?> verifyTwoFactorAuth(@RequestBody TwoFactorRequest twoFactorRequest) {
        try {
            boolean isValid = userAccountService.verify2FA(twoFactorRequest);
            if (isValid) {
                return ResponseEntity.ok().body(new ApiResponse("2Fa Verification successful", "success", null));
            }
            return ResponseEntity.badRequest().body("Invalid 2FA code");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(e.getMessage(), "error", null));
        }
    }

    //user nach ID suchen
    @GetMapping("/profile/{userId}")
    public ResponseEntity<UserProfileResponse> getUserProfileById(@PathVariable Long userId) {
        try {
            UserProfileResponse userProfileResponse = userProfileService.getUserProfileById(userId);
            return ResponseEntity.ok(userProfileResponse);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    //user nach namen suchen
    @GetMapping("/profile/search")
    public ResponseEntity<List<UserProfileSimpleResponse>> searchUserProfiles(@RequestParam String username) {
        try {
            List<UserProfileSimpleResponse> users = userProfileService.findUsersByUsername(username);
            return ResponseEntity.ok(users);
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

}
