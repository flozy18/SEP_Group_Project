package com.example.backend.socialFeed.services;

import com.example.backend.activity.entities.Activity;
import com.example.backend.activity.entities.enums.ActivityVisibility;
import com.example.backend.activity.repositories.ActivityRepository;
import com.example.backend.socialFeed.dtos.SocialFeedEntryResponse;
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
        Activity activity = activityRepository.findActivityById(activityId);

        SocialFeedEntry s = new SocialFeedEntry();
        s.setActivity(activity);
        s.setComments(new ArrayList<>());
        s.setLikes(new ArrayList<>());

        socialFeedEntryRepository.save(s);
    }

    public List<SocialFeedEntryResponse> getSocialFeedEntries(Long userId) {
        List<SocialFeedEntry> allSocialFeedEntries = socialFeedEntryRepository.findAll();
        List<SocialFeedEntryResponse> socialFeedEntryResponses = new ArrayList<>();
        UserAccount userAccount = userAccountRepository.findUserAccountById(userId);

        if(userAccount.getRole().equals(Role.REGULAR)) {
            for (SocialFeedEntry socialFeedEntry : allSocialFeedEntries) {
                if (socialFeedEntry.getActivity()
                        .getVisibility()
                        .equals(ActivityVisibility.PUBLIC)) {

                    socialFeedEntryResponses.add(this.createSocialFeedEntryResponse(socialFeedEntry));
                }
                else if (socialFeedEntry.getActivity()
                        .getVisibility()
                        .equals(ActivityVisibility.FRIENDS_ONLY)) {
                    if (socialFeedEntry.getActivity()
                            .getRegularUser()
                            .getFriends()
                            .stream()
                            .anyMatch(x -> x.getId().equals(userId))) {
                        socialFeedEntryResponses.add(this.createSocialFeedEntryResponse(socialFeedEntry));
                    }
                }
                else if (socialFeedEntry.getActivity()
                        .getVisibility()
                        .equals(ActivityVisibility.PRIVATE)
                        && socialFeedEntry.getActivity()
                        .getRegularUser()
                        .getId()
                        .equals(userId)) {
                    socialFeedEntryResponses.add(this.createSocialFeedEntryResponse(socialFeedEntry));
                }
            }
        }
        else {
            for (SocialFeedEntry socialFeedEntry : allSocialFeedEntries) {
                socialFeedEntryResponses.add(this.createSocialFeedEntryResponse(socialFeedEntry));
            }
        }


        return socialFeedEntryResponses;
    }

    private SocialFeedEntryResponse createSocialFeedEntryResponse(SocialFeedEntry socialFeedEntry) {
        SocialFeedEntryResponse s = new SocialFeedEntryResponse();

        s.setSocialFeedEntryId(socialFeedEntry.getId());
        s.setLikes(socialFeedEntry.getLikes()
                .parallelStream()
                .map(x -> x.getUserId())
                .collect(Collectors.toList()));
        s.setUsername(socialFeedEntry.getActivity().getRegularUser().getUsername());
        s.setActivityId(socialFeedEntry.getActivity().getId());
        s.setActivityName(socialFeedEntry.getActivity().getName());
        s.setActivityType(socialFeedEntry.getActivity().getType());
        s.setVisibility(socialFeedEntry.getActivity().getVisibility());
        s.setDate(socialFeedEntry.getActivity().getDate());
        s.setTotalDuration(socialFeedEntry.getActivity().getTotalDuration());
        s.setTotalDistance(socialFeedEntry.getActivity().getTotalDistance());
        s.setTotalHeightGain(socialFeedEntry.getActivity().getTotalHeightGain());
        s.setAvgSpeed(socialFeedEntry.getActivity().getAvgSpeed());
        s.setCaloriesBurned(socialFeedEntry.getActivity().getCaloriesBurned());

        return s;
    }
}
