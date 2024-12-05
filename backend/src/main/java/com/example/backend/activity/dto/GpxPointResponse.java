package com.example.backend.activity.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.time.ZonedDateTime;

@Builder
@Data
public class GpxPointResponse {

    //fuer die map
    private Double latitude;
    private Double longitude;
}
