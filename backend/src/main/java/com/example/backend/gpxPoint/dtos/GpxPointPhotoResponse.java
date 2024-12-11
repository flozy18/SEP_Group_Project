package com.example.backend.gpxPoint.dtos;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class GpxPointPhotoResponse {
    private long id;
    private String photo; //base64-codiert
    private String caption;
    private long gpxPointId;
}
