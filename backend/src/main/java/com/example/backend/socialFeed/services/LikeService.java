package com.example.backend.socialFeed.services;

import com.example.backend.socialFeed.entities.Like;
import com.example.backend.socialFeed.entities.SocialFeedEntry;
import com.example.backend.socialFeed.repositories.LikeRepository;
import com.example.backend.socialFeed.repositories.SocialFeedEntryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class LikeService {

    private final SocialFeedEntryRepository socialFeedEntryRepository;
    private final LikeRepository likeRepository;

    @Autowired
    public LikeService(SocialFeedEntryRepository socialFeedEntryRepository, LikeRepository likeRepository) {
        this.socialFeedEntryRepository = socialFeedEntryRepository;
        this.likeRepository = likeRepository;
    }

    public List<Long> getLikes(Long socialFeedEntryId) {
        SocialFeedEntry socialFeedEntry = socialFeedEntryRepository.findById(socialFeedEntryId)
                .orElseThrow(() ->
                        new RuntimeException("Ein SocialFeed mit der id:" + socialFeedEntryId + " konnte nicht gefunden werden.")
                );

        return socialFeedEntry.getLikes()
                .stream()
                .map(Like::getUserId)
                .collect(Collectors.toList());
    }

    public List<Long> addALike(Long socialFeedEntryId, Long userId) {
        SocialFeedEntry socialFeedEntry = socialFeedEntryRepository.findById(socialFeedEntryId)
                .orElseThrow(() ->
                    new RuntimeException("Ein SocialFeed mit der id:" + socialFeedEntryId + " konnte nicht gefunden werden.")
                );

        if(socialFeedEntry.getLikes()
                          .stream()
                          .noneMatch(l -> l.getUserId().equals(userId))) {
            Like like = new Like();
            like.setSocialFeedEntry(socialFeedEntry);
            like.setUserId(userId);

            socialFeedEntry.getLikes().add(like);

            socialFeedEntryRepository.save(socialFeedEntry);
        }

        return socialFeedEntry.getLikes()
                .stream()
                .map(Like::getUserId)
                .collect(Collectors.toList());
    }

    public List<Long> removeALike(Long socialFeedEntryId, Long userId) {
        Like like = likeRepository.findBySocialFeedEntryIdAndUserId(socialFeedEntryId, userId);
        likeRepository.delete(like);

        SocialFeedEntry socialFeedEntry = socialFeedEntryRepository.findById(socialFeedEntryId)
                .orElseThrow(() ->
                        new RuntimeException("Ein SocialFeed mit der id:" + socialFeedEntryId + " konnte nicht gefunden werden.")
                );

        return socialFeedEntry.getLikes()
                .stream()
                .map(Like::getUserId)
                .collect(Collectors.toList());
    }
}
