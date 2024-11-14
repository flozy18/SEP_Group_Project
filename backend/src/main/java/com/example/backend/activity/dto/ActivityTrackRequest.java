package com.example.backend.activity.dto;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class ActivityTrackRequest {
    private Long activityId;
    private MultipartFile gpxActivityTrack;
}
