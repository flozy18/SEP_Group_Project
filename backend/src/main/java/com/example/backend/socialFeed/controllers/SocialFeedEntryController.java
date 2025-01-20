package com.example.backend.socialFeed.controllers;

import com.example.backend.socialFeed.dtos.CommentResponse;
import com.example.backend.socialFeed.services.CommentService;
import com.example.backend.socialFeed.services.LikeService;
import com.example.backend.socialFeed.services.SocialFeedEntryService;
import com.example.backend.socialFeed.dtos.SocialFeedEntryResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/socialFeed")
@CrossOrigin(origins = "http://localhost:4200")
public class SocialFeedEntryController {

    private final SocialFeedEntryService socialFeedEntryService;
    private final LikeService likeService;
    private final CommentService commentService;

    @Autowired
    public SocialFeedEntryController(SocialFeedEntryService socialFeedEntryService, LikeService likeService, CommentService commentService) {
        this.socialFeedEntryService = socialFeedEntryService;
        this.likeService = likeService;
        this.commentService = commentService;
    }

    @GetMapping("/{userId}")
    public ResponseEntity<List<SocialFeedEntryResponse>> getSocialFeedEntries(@PathVariable Long userId) {
        try {
            List<SocialFeedEntryResponse> socialFeedEntries = this.socialFeedEntryService.getSocialFeedEntries(userId);
            return ResponseEntity.ok(socialFeedEntries);
        }
        catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().build();
        }
    }

    //
    // LIKES
    //

    @GetMapping("/{socialFeedEntryId}/likes")
    public ResponseEntity<List<Long>> getLikes(@PathVariable Long socialFeedEntryId) {
        try {
            List<Long> likes = this.likeService.getLikes(socialFeedEntryId);
            return ResponseEntity.ok(likes);
        }
        catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/activity/{activityId}/likes")
    public ResponseEntity<Integer> getLikesByActivityId(@PathVariable Long activityId) {
        try {
            Integer likes = this.likeService.getLikesByActivityId(activityId);
            return ResponseEntity.ok(likes);
        }
        catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/user/{userId}/likes")
    public ResponseEntity<Integer> getAllLikes(@PathVariable Long userId) {
        try {
            Integer likes = this.likeService.getAllLikes(userId);
            return ResponseEntity.ok(likes);
        }
        catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/{socialFeedEntryId}/addALike/{userId}")
    public ResponseEntity<String> addALike(@PathVariable Long socialFeedEntryId, @PathVariable Long userId) {
        try {
            this.likeService.addALike(socialFeedEntryId, userId);
            return ResponseEntity.ok("Der Like wurde erfolgreich hinzugefügt.");
        }
        catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{socialFeedEntryId}/removeALike/{userId}")
    public ResponseEntity<String> removeALike(@PathVariable Long socialFeedEntryId, @PathVariable Long userId) {
        try {
            this.likeService.removeALike(socialFeedEntryId, userId);
            return ResponseEntity.ok("Der Like wurde erfolgreich entfernt.");
        }
        catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().build();
        }
    }


    //
    // COMMENTS
    //

    @GetMapping("/{socialFeedEntryId}/comments")
    public ResponseEntity<List<CommentResponse>> getComments(@PathVariable Long socialFeedEntryId) {
        try {
            List<CommentResponse> comments = this.commentService.getComments(socialFeedEntryId);
            return ResponseEntity.ok(comments);
        }
        catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/activity/{activityId}/comments")
    public ResponseEntity<List<CommentResponse>> getCommentsByActivityId(@PathVariable Long activityId) {
        try {
            List<CommentResponse> comments = this.commentService.getCommentsByActivityId(activityId);
            return ResponseEntity.ok(comments);
        }
        catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/{socialFeedEntryId}/addAComment/{authorId}")
    public ResponseEntity<Map<String, String>> addAComment(@PathVariable Long socialFeedEntryId, @PathVariable Long authorId, @RequestParam String content) {
        try {
            this.commentService.addAComment(socialFeedEntryId, authorId, content);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Der Kommentar wurde erfolgreich hinzugefügt.");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().build();
        }
    }

//Lydie: hab bisschen angepasst damit es mit Frontend passt
    @DeleteMapping("/removeAComment/{commentId}/{removerId}")
    public ResponseEntity<Map<String, String>> removeAComment(@PathVariable Long commentId, @PathVariable Long removerId) {
        try {
            commentService.removeAComment(commentId, removerId);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Der Kommentar wurde erfolgreich gelöscht.");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Fehler beim Löschen des Kommentars.");
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

}
