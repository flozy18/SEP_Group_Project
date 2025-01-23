package com.example.backend.socialFeed.services;

import com.example.backend.activity.entities.Activity;
import com.example.backend.activity.entities.enums.ActivityVisibility;
import com.example.backend.activity.repositories.ActivityRepository;
import com.example.backend.socialFeed.dtos.SocialFeedEntryResponse;
import com.example.backend.socialFeed.entities.Like;
import com.example.backend.socialFeed.entities.SocialFeedEntry;
import com.example.backend.socialFeed.repositories.SocialFeedEntryRepository;
import com.example.backend.user.entities.UserAccount;
import com.example.backend.user.entities.enums.Role;
import com.example.backend.user.repositories.UserAccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SocialFeedEntryService {

    private final SocialFeedEntryRepository socialFeedEntryRepository;
    private final ActivityRepository activityRepository;
    private final UserAccountRepository userAccountRepository;

    @Autowired
    public SocialFeedEntryService(SocialFeedEntryRepository socialFeedEntryRepository , ActivityRepository activityRepository, UserAccountRepository userAccountRepository) {
        this.socialFeedEntryRepository = socialFeedEntryRepository;
        this.activityRepository = activityRepository;
        this.userAccountRepository = userAccountRepository;
    }

    public void createSocialFeedEntry(Long activityId) {
        SocialFeedEntry s = new SocialFeedEntry();
        s.setActivityId(activityId);
        s.setComments(new ArrayList<>());
        s.setLikes(new ArrayList<>());

        socialFeedEntryRepository.save(s);
    }

    public List<SocialFeedEntryResponse> getSocialFeedEntries(Long userId) {
        List<SocialFeedEntry> allSocialFeedEntries = socialFeedEntryRepository.findAll();
        List<SocialFeedEntryResponse> socialFeedEntryResponses = new ArrayList<>();
        UserAccount userAccount = userAccountRepository.findUserAccountById(userId);

        if(userAccount.getRole().equals(Role.ADMIN)) {
            for (SocialFeedEntry socialFeedEntry : allSocialFeedEntries) {
                socialFeedEntryResponses.add(this.createSocialFeedEntryResponse(socialFeedEntry));
            }
        }
        else {
            for (SocialFeedEntry socialFeedEntry : allSocialFeedEntries) {
                Activity activity = activityRepository.findById(socialFeedEntry.getActivityId())
                        .orElseThrow(() ->
                                new RuntimeException("Eine Aktivität mit der id:" + socialFeedEntry.getActivityId() + " konnte nicht gefunden werden.")
                        );

                if (activity.getRegularUser()
                        .getId()
                        .equals(userId)) {
                    socialFeedEntryResponses.add(this.createSocialFeedEntryResponse(socialFeedEntry));
                }
                else {
                    if (activity.getVisibility()
                            .equals(ActivityVisibility.PUBLIC)) {
                        socialFeedEntryResponses.add(this.createSocialFeedEntryResponse(socialFeedEntry));
                    }
                    else if (activity.getVisibility()
                            .equals(ActivityVisibility.FRIENDS_ONLY)) {
                        if (activity.getRegularUser()
                                .getFriends()
                                .stream()
                                .anyMatch(x -> x.getId().equals(userId))) {
                            socialFeedEntryResponses.add(this.createSocialFeedEntryResponse(socialFeedEntry));
                        }
                    }
                }
            }
        }

        return socialFeedEntryResponses;
    }

    private SocialFeedEntryResponse createSocialFeedEntryResponse(SocialFeedEntry socialFeedEntry) {
        SocialFeedEntryResponse s = new SocialFeedEntryResponse();

        Activity activity = activityRepository.findById(socialFeedEntry.getActivityId())
                .orElseThrow(() ->
                        new RuntimeException("Eine Aktivität mit der id:" + socialFeedEntry.getActivityId() + " konnte nicht gefunden werden.")
                );

        s.setSocialFeedEntryId(socialFeedEntry.getId());
        s.setLikes(socialFeedEntry.getLikes()
                .parallelStream()
                .map(Like::getUserId)
                .collect(Collectors.toList()));
        s.setUsername(activity.getRegularUser().getUsername());
        s.setActivityId(activity.getId());
        s.setActivityName(activity.getName());
        s.setActivityType(activity.getType());
        s.setVisibility(activity.getVisibility());
        s.setDate(activity.getDate());
        s.setTotalDuration(activity.getTotalDuration());
        s.setTotalDistance(activity.getTotalDistance());
        s.setTotalHeightGain(activity.getTotalHeightGain());
        s.setAvgSpeed(activity.getAvgSpeed());
        s.setCaloriesBurned(activity.getCaloriesBurned());

        return s;
    }
}
