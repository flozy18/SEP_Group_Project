package com.example.backend.user.controllers;

import com.example.backend.user.dto.LoginRequest;
import com.example.backend.user.dto.RegistrationRequest;
import com.example.backend.user.dto.TwoFactorRequest;
import com.example.backend.user.entities.UserAccount;
import com.example.backend.user.services.UserAccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("http://localhost:8080")
@CrossOrigin(origins ="http://localhost:63342")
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
            userAccountService.registerUser(registrationRequest);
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

    //user suchen
    @GetMapping("/profile/{userId}")
    public ResponseEntity<?> getUserAccount(@PathVariable Long userId) {
        try {
            UserAccount userAccount = userAccountService.getUserAccountById(userId);
            return ResponseEntity.ok(userAccount);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

//    //user bearbeiten
//    @PutMapping("/profile/{userId}")
//    public ResponseEntity<?> updateUserAccount
//    (
//            @PathVariable Long userId,
//            @RequestBody UserProfileUpdateRequest updateRequest) {
//        try {
//            UserAccount updatedUser = userAccountService.updateUserAccount(userId, updateRequest);
//            return ResponseEntity.ok(updatedUser);
//        } catch (Exception e) {
//            return ResponseEntity.badRequest().body(e.getMessage());
//        }
//    }

//    //user deleten
//    @DeleteMapping("/profile/{userId}")
//    public ResponseEntity<?> deleteUserAccount(@PathVariable Long userId) {
//        try {
//            userAccountService.deleteUserAccount(userId);
//            return ResponseEntity.ok().body("User account deleted successfully");
//        } catch (Exception e) {
//            return ResponseEntity.badRequest().body(e.getMessage());
//        }
//    }

    //Methoden fuer User suchen und erstellen
//    @GetMapping("/users")
//    public ResponseEntity<List<User>> getUsers() {
//        return new ResponseEntity<>(this.userService.findAll(), HttpStatus.OK);
//    }
//
//    @PostMapping("/users")
//    public ResponseEntity<User> addUser(@RequestBody User user) {
//        userService.save(user);
//        return null;
//    }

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
