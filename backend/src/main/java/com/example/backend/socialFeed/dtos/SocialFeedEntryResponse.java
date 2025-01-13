package com.example.backend.socialFeed.dtos;

import com.example.backend.activity.entities.enums.ActivityType;
import com.example.backend.activity.entities.enums.ActivityVisibility;
import com.example.backend.socialFeed.entities.Comment;
import com.example.backend.socialFeed.entities.Like;
import lombok.Data;

import java.time.ZonedDateTime;
import java.util.List;

@Data
public class SocialFeedEntryResponse {

    private long socialFeedEntryId;
    private List<Comment> comments;
    private List<Like> likes;

    private String username;

    private long activityId;
    private String activityName;
    private ActivityType activityType;
    private ActivityVisibility visibility;
    private ZonedDateTime date;
    private long totalDuration;
    private double totalDistance;
    private double totalHeightGain;
    private double avgSpeed;
    private double caloriesBurned;
}
