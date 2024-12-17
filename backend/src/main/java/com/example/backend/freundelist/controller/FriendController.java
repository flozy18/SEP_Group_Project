package com.example.backend.freundelist.controller;
import com.example.backend.freundelist.dto.FriendRequestDto;

import com.example.backend.freundelist.dto.RequestDtoName;
import com.example.backend.freundelist.entities.FriendRequest;
import com.example.backend.freundelist.entities.RequestStatus;
import com.example.backend.freundelist.service.FriendService;
import com.example.backend.user.dto.UserDto;
import com.example.backend.user.dto.UserProfileResponse;
import com.example.backend.user.entities.UserAccount;
import com.example.backend.user.entities.enums.Role;
import com.example.backend.user.repositories.UserAccountRepository;
import com.example.backend.user.services.UserProfileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/friends")
@CrossOrigin(origins = "http://localhost:4200")
public class FriendController {

    @Autowired
    private FriendService friendService;
    @Autowired
    UserAccountRepository userAccountRepository;
    @Autowired
    UserProfileService userProfileService;

    @PostMapping("/send-request/{senderId}/{receiverId}")
    public ResponseEntity<Map<String, String>> sendFriendRequest(
            @PathVariable Long senderId,
            @PathVariable Long receiverId) {
        // Prüfe, ob die Benutzer existieren
        UserAccount sender = userAccountRepository.findUserAccountById(senderId);
        UserAccount receiver = userAccountRepository.findUserAccountById(receiverId);

        if (friendService.nullChecker(sender, receiver)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Benutzer nicht gefunden"));
        }

        if (senderId.equals(receiverId)) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Du kannst keine Freundschaftsanfrage an dich selbst schicken."));
        }
        if (friendService.isFriendOf(senderId, receiverId)) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Ihr seid bereits befreundet."));
        }

        if (friendService.checkFriendRequest(senderId, receiverId)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("message", "Es besteht schon eine Freundschaftsanfrage."));
        }



        friendService.sendFriendRequest(new FriendRequestDto(0, senderId, receiverId));

        return ResponseEntity.ok(Map.of("message", "Freundschaftsanfrage wurde erfolgreich gesendet."));
    }



    @PostMapping("/accept-request")
    public ResponseEntity<Map<String, String>> acceptFriendRequest(@RequestBody FriendRequestDto friendRequestDto) {
        friendService.addFriend(friendRequestDto);

        // JSON-Antwort erstellen
        Map<String, String> response = new HashMap<>();
        response.put("message", "Friend request accepted successfully.");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/reject-request")
    public ResponseEntity<Map<String, String>> rejectFriendRequest(@RequestBody FriendRequestDto friendRequestDto) {
        friendService.rejectFriend(friendRequestDto);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Friend request rejected successfully.");
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/delete-friend")
    public ResponseEntity<Map<String, String>> deleteFriend(@RequestBody FriendRequestDto friendRequestDto) {
        friendService.deleteFriend(friendRequestDto);

        // JSON-Antwort zurückgeben
        Map<String, String> response = new HashMap<>();
        response.put("message", "Friend deleted successfully.");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/requests/{userId}")
    public ResponseEntity<List<RequestDtoName>> getFriendRequests(@PathVariable Long userId) {
        List<RequestDtoName> friendRequests = friendService.checkFriendRequest(userId);
        return ResponseEntity.ok(friendRequests);
    }

    @GetMapping("getFriendList/{requesterId}/{targetUserId}")
    public ResponseEntity<?> getFriendList(@PathVariable Long requesterId, @PathVariable Long targetUserId) {
        UserAccount requester = userAccountRepository.findUserAccountById(requesterId);
        boolean isAdmin = requester.getRole().equals(Role.ADMIN);
        try {
            List<UserDto> friends = friendService.getFriendList(requesterId, targetUserId);

            // Zusätzliche Prüfung: Admin, Freund oder öffentliche Liste
            if (!isAdmin && !requesterId.equals(targetUserId)) {
                boolean isFriend = friendService.isFriendOf(requesterId, targetUserId);
                boolean isPublic = friendService.isFriendListPublic(targetUserId);

                if (!isFriend && !isPublic) {
                    return ResponseEntity.status(HttpStatus.FORBIDDEN)
                            .body("Access denied: You are not a friend of the user, and the list is private.");
                }
            }

            return ResponseEntity.ok(friends);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Ein Fehler ist aufgetreten.");
        }

    }

    @GetMapping("getFriendProfile/{requesterId}/{targetUserId}")
    public ResponseEntity<?> getFriendProfile(
            @PathVariable Long requesterId,
            @PathVariable Long targetUserId) {
        boolean isFriend = friendService.isFriendOf(requesterId, targetUserId);

        if (isFriend) {
            UserProfileResponse userProfileResponse = userProfileService.getUserProfileByUserId(targetUserId);
            return ResponseEntity.ok(userProfileResponse);
        } else {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Der Benutzer ist nicht Ihr Freund");
        }
    }
    @GetMapping("/status/{userId}")
    public ResponseEntity<String> getFriendlistStatus(@PathVariable Long userId) {
        boolean isPublic = friendService.isFriendListPublic(userId);
        String status = isPublic ? "public" : "private";
        return ResponseEntity.ok(status);
    }
}
