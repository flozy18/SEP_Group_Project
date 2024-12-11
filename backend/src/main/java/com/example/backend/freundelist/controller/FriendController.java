package com.example.backend.freundelist.controller;
import com.example.backend.freundelist.dto.FriendRequestDto;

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
import java.util.List;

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

    @PostMapping("/send-request")
    public ResponseEntity<String> sendFriendRequest(@RequestBody FriendRequestDto friendRequestDto) {
        // Hole den Sender und Empfänger basierend auf den IDs
        UserAccount sender = userAccountRepository.findUserAccountById(friendRequestDto.getSenderId());
        UserAccount receiver = userAccountRepository.findUserAccountById(friendRequestDto.getReceiverId());

        if (friendService.nullChecker(sender, receiver)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Benutzer nicht gefunden");
        }

        // Prüfe, ob der Sender sich selbst eine Anfrage senden will
        if (sender.getId().equals(receiver.getId())) {
            return ResponseEntity.badRequest().body("Du kannst keine Freundschaftsanfrage an dich selbst schicken.");
        }

        // Prüfe, ob bereits eine Freundschaftsanfrage besteht
        if (friendService.checkFriendRequest(sender.getId(), receiver.getId())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Es besteht schon eine Freundschaftsanfrage.");
        }

        // Prüfe, ob die beiden Benutzer bereits Freunde sind
        if (friendService.isFriendOf(sender.getId(), receiver.getId())) {
            return ResponseEntity.badRequest().body("Ihr seid bereits befreundet.");
        }

        // Freundschaftsanfrage erstellen und senden
        FriendRequest friendRequest = new FriendRequest();
        friendRequest.setSender(sender);
        friendRequest.setReceiver(receiver);
        friendRequest.setCreatedDate(LocalDateTime.now());
        friendRequest.setStatus(RequestStatus.PENDING);

        friendService.sendFriendRequest(friendRequestDto);

        return ResponseEntity.ok("Freundschaftsanfrage wurde erfolgreich gesendet.");
    }

    @PostMapping("/accept-request")
    public ResponseEntity<String> acceptFriendRequest(@RequestBody FriendRequestDto friendRequestDto) {
        friendService.addFriend(friendRequestDto);
        return ResponseEntity.ok("Friend request accepted successfully.");
    }

    @PostMapping("/reject-request")
    public ResponseEntity<String> rejectFriendRequest(@RequestBody FriendRequestDto friendRequestDto) {
        friendService.rejectFriend(friendRequestDto);
        return ResponseEntity.ok("Friend request rejected successfully.");
    }

    @DeleteMapping("/delete-friend")
    public ResponseEntity<String> deleteFriend(@RequestBody FriendRequestDto friendRequestDto) {
        friendService.deleteFriend(friendRequestDto);
        return ResponseEntity.ok("Friend deleted successfully.");
    }

    @GetMapping("/requests/{userId}")
    public ResponseEntity<List<FriendRequest>> getFriendRequests(@PathVariable Long userId) {
        List<FriendRequest> friendRequests = friendService.checkFriendRequest(userId);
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
}
