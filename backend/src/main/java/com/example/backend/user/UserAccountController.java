package com.example.backend.user;

import com.example.backend.dto.LoginRequest;
import com.example.backend.dto.RegistrationRequest;
import com.example.backend.dto.TwoFactorRequest;
import com.example.backend.dto.UserProfileUpdateRequest;
import org.apache.catalina.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin(origins ="http://localhost:4200")
public class UserAccountController {
    private final UserAccountService userAccountService;

    @Autowired
    public UserAccountController(UserAccountService userAccountService) {
        this.userAccountService = userAccountService;
    }

    //user registrieren
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody RegistrationRequest registrationRequest) {
        try {
            UserAccount registeredUser = userAccountService.registerUser(registrationRequest);
            return ResponseEntity.ok(registeredUser);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

//    //user loginUser
//    @PostMapping("/login")
//    public ResponseEntity<?> loginUser(@RequestBody LoginRequest loginRequest) {
//        try {
//            String token = userAccountService.loginUser(loginRequest);
//            return ResponseEntity.ok().body(token);
//        } catch (Exception e) {
//            return ResponseEntity.badRequest().body(e.getMessage());
//        }
//    }
//
//    //user 2fa eingabe
//    @PostMapping("/verify-2fa")
//    public ResponseEntity<?> verifyTwoFactorAuth(@RequestBody TwoFactorRequest twoFactorRequest) {
//        try {
//            boolean isValid = userAccountService.verifyTwoFactorAuth(twoFactorRequest);
//            if (isValid) {
//                return ResponseEntity.ok().body("2FA verification successful");
//            }
//            return ResponseEntity.badRequest().body("Invalid 2FA code");
//        } catch (Exception e) {
//            return ResponseEntity.badRequest().body(e.getMessage());
//        }
//    }
//
//    //user suchen
//    @GetMapping("/profile/{userId}")
//    public ResponseEntity<?> getUserProfile(@PathVariable Long userId) {
//        try {
//            User user = userService.getUserProfile(userId);
//            return ResponseEntity.ok(user);
//        } catch (Exception e) {
//            return ResponseEntity.notFound().build();
//        }
//    }
//
//    //user bearbeiten
//    @PutMapping("/profile/{userId}")
//    public ResponseEntity<?> updateUserProfile(
//            @PathVariable Long userId,
//            @RequestBody UserProfileUpdateRequest updateRequest) {
//        try {
//            User updatedUser = userService.updateUserProfile(userId, updateRequest);
//            return ResponseEntity.ok(updatedUser);
//        } catch (Exception e) {
//            return ResponseEntity.badRequest().body(e.getMessage());
//        }
//    }
//
//    //user deleten
//    @DeleteMapping("/profile/{userId}")
//    public ResponseEntity<?> deleteUserProfile(@PathVariable Long userId) {
//        try {
//            userService.deleteUserProfile(userId);
//            return ResponseEntity.ok().body("User profile deleted successfully");
//        } catch (Exception e) {
//            return ResponseEntity.badRequest().body(e.getMessage());
//        }
//    }
    //Methoden fuer User suchen und erstellen
    /*
    @GetMapping("/users")
    public ResponseEntity<List<User>> getUsers() {
        return new ResponseEntity<>(this.userService.findAll(), HttpStatus.OK);
    }

    @PostMapping("/users")
    public ResponseEntity<User> addUser(@RequestBody User user) {
        userService.save(user);
        return null;
    }
    */

    //Controller fuer UserProfile
    /*
     @PutMapping("/{userId}")
    public ResponseEntity<UserProfile> updateProfile(
            @PathVariable Long userId,
            @RequestBody UserProfile userProfile) {
        return ResponseEntity.ok(userService.updateProfile(userId, userProfile));
    }

    @GetMapping("/{userId}/summary")
    public ResponseEntity<ActivitySummary> getActivitySummary(@PathVariable Long userId) {
        return ResponseEntity.ok(userService.getActivitySummary(userId));
    }

    @GetMapping("/{userId}/activities")
    public ResponseEntity<List<ActivityTrack>> getActivities(@PathVariable Long userId) {
        return ResponseEntity.ok(userService.getActivities(userId));
    }
    */

}
