package com.example.backend.user.controllers;

import com.example.backend.user.dto.*;
import com.example.backend.user.services.MailService;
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
    private final MailService mailService;

    @Autowired
    public UserAccountController(UserAccountService userAccountService, MailService mailService) {
        this.userAccountService = userAccountService;
        this.mailService = mailService;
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


    @GetMapping("/information/{username}")
    public CurrentUserInformationDTO getUser(@PathVariable String username) {
        return userAccountService.getUserInformation(username);
    }

    @PostMapping("/friend/listchange")
    public ResponseEntity<?> listChange(@RequestBody IsFriendListRequest isFriendListRequest) {
        userAccountService.changeListStatus(isFriendListRequest);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/logout/{userId}")
    public ResponseEntity<?> logoutUser(@PathVariable Long userId) {
        try {
            this.userAccountService.logoutUser(userId);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/testMailService")
    public ResponseEntity<?> testMailService(@RequestParam("email") String email) {
        try {
            this.mailService.testMailService(email);
            return ResponseEntity.ok("Test bestanden.");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().build();
        }
    }
}
