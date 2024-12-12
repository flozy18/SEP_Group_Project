package com.example.backend.activity.dto;

import lombok.Builder;
import lombok.Data;

import java.time.ZonedDateTime;

@Builder
@Data
public class ElevationPointResponse {

    private ZonedDateTime timestamp;
    private Double elevation;
}
