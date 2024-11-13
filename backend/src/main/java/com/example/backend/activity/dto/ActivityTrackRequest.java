package com.example.backend.activity.dto;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Data
@Getter
@Setter
public class ActivityTrackRequest
{
    private double lat;
    private double lng;
    private double height;
    private LocalDateTime timestamp;
}
