package com.example.backend.socialFeed;

import com.example.backend.socialFeed.dtos.SocialFeedEntryResponse;
import com.example.backend.socialFeed.entities.SocialFeedEntry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class SocialFeedEntryService {

    @Autowired
    private SocialFeedEntryRepository socialFeedEntryRepository;

    public List<SocialFeedEntryResponse> getSocialFeedEntries(Long userId) {
        List<SocialFeedEntry> allSocialFeedEntries = socialFeedEntryRepository.findAll();
        List<SocialFeedEntryResponse> socialFeedEntryResponses = new ArrayList<>();

        for (SocialFeedEntry socialFeedEntry : allSocialFeedEntries) {
            SocialFeedEntryResponse s = new SocialFeedEntryResponse();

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
            s.setComments(socialFeedEntry.getComments());
            s.setLikes(socialFeedEntry.getLikes());

            socialFeedEntryResponses.add(s);
        }

        return socialFeedEntryResponses;
    }

    public void createSocialFeedEntry(Long activityId, Long userId) {
        
    }
}
