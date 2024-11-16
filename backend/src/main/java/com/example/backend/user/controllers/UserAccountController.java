package com.example.backend.user.controllers;

import com.example.backend.user.dto.LoginRequest;
import com.example.backend.user.dto.RegistrationRequest;
import com.example.backend.user.entities.UserProfile;
import com.example.backend.user.dto.TwoFactorRequest;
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
    @PostMapping(value = "/register", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> registerUser(
            @RequestPart("registrationRequest") RegistrationRequest registrationRequest,
            @RequestPart(value = "profilePicture", required = false) MultipartFile profilePicture) {
        try {
            userAccountService.registerUser(registrationRequest, profilePicture);
            return ResponseEntity.ok().body("Registration successful");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    //user loginUser
    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@RequestBody LoginRequest loginRequest) {
        try {
            userAccountService.loginUser(loginRequest);
            return ResponseEntity.ok().body("Login successful");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    //user 2fa eingabe
    @PostMapping("/verify-2fa")
    public ResponseEntity<?> verifyTwoFactorAuth(@RequestBody TwoFactorRequest twoFactorRequest) {
        try {
            boolean isValid = userAccountService.verify2FA(twoFactorRequest);
            if (isValid) {
                return ResponseEntity.ok().body("2FA verification successful");
            }
            return ResponseEntity.badRequest().body("Invalid 2FA code");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    //user nach ID suchen
    @GetMapping("/profile/{userId}")
    public ResponseEntity<?> getUserProfileById(@PathVariable Long userId) {
        try {
            UserProfile userProfile = userProfileService.getUserProfileById(userId);
            return ResponseEntity.ok(userProfile);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    //user nach namen suchen
    @GetMapping("/profile/search")
    public ResponseEntity<?> findUserProfileByUsername(@RequestParam String username) {
        try {
            //khady: hier sollte ine liste von userprofiles zurückgegeben werden (wenn die suche zb kh ist dann passsen die profile mit den usernamen khady und khaaady, also muss es nicht immer nur genau ein profil sein)
            List<UserProfile> userProfile = userProfileService.findUserProfilesByUsername(username);
            return ResponseEntity.ok(userProfile);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}
