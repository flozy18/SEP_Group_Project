package com.example.backend.socialFeed;

import com.example.backend.socialFeed.dtos.SocialFeedEntryResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/socialFeed")
@CrossOrigin(origins = "http://localhost:4200")
public class SocialFeedEntryController {

    @Autowired
    private final SocialFeedEntryService socialFeedEntryService;

    public SocialFeedEntryController(SocialFeedEntryService socialFeedEntryService) {
        this.socialFeedEntryService = socialFeedEntryService;
    }

    @GetMapping("/{userId}")
    public ResponseEntity<List<SocialFeedEntryResponse>> getAll(@PathVariable Long userId) {
        try {
            List<SocialFeedEntryResponse> socialFeedEntries = this.socialFeedEntryService.getSocialFeedEntries(userId);
            return ResponseEntity.ok(socialFeedEntries);
        }
        catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().build();
        }
    }
}
