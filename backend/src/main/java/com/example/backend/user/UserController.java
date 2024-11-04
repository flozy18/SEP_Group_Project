 package sepmove.user;

import org.apache.catalina.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sepmove.activity.ActivitySummary;
import sepmove.activity.ActivityTrack;
import sepmove.dto.LoginRequest;
import sepmove.dto.RegistrationRequest;
import sepmove.dto.TwoFactorRequest;
import sepmove.dto.UserProfileUpdateRequest;

import java.util.List;

@RestController
@CrossOrigin(origins ="http://localhost:4200")
public class UserController {
    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    //user registrieren
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody RegistrationRequest registrationRequest) {
        try {
            User registeredUser = userService.registerUser(registrationRequest);
            return ResponseEntity.ok(registeredUser);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    //user login
    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@RequestBody LoginRequest loginRequest) {
        try {
            String token = userService.loginUser(loginRequest);
            return ResponseEntity.ok().body(token);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    //user 2fa eingabe
    @PostMapping("/verify-2fa")
    public ResponseEntity<?> verifyTwoFactorAuth(@RequestBody TwoFactorRequest twoFactorRequest) {
        try {
            boolean isValid = userService.verifyTwoFactorAuth(twoFactorRequest);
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
    public ResponseEntity<?> getUserProfile(@PathVariable Long userId) {
        try {
            User user = userService.getUserProfile(userId);
            return ResponseEntity.ok(user);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    //user bearbeiten
    @PutMapping("/profile/{userId}")
    public ResponseEntity<?> updateUserProfile(
            @PathVariable Long userId,
            @RequestBody UserProfileUpdateRequest updateRequest) {
        try {
            User updatedUser = userService.updateUserProfile(userId, updateRequest);
            return ResponseEntity.ok(updatedUser);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    //user deleten
    @DeleteMapping("/profile/{userId}")
    public ResponseEntity<?> deleteUserProfile(@PathVariable Long userId) {
        try {
            userService.deleteUserProfile(userId);
            return ResponseEntity.ok().body("User profile deleted successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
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
