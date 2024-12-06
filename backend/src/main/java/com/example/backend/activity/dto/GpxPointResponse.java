package com.example.backend.activity.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.time.ZonedDateTime;

@Builder
@Data
public class GpxPointResponse {

    // zur jeder kooordinate wird die id von gpx_point mitgegeben
    private Long gpxPointId;

    //koordinaten fuer die map
    private Double latitude;
    private Double longitude;
}
