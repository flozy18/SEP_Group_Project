package com.example.backend.gpxPoint.dtos;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class SelectGpxPointResponse {

    private Long id;
    private Double latitude;
    private Double longitude;
    private boolean hasPhoto;
    private boolean hasCaption;
}
