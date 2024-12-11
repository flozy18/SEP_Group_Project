package com.example.backend.gpxPoint.dtos;

import lombok.Data;

@Data
public class GpxPointPhotoResponse {
    private long id;
    private String photo; //base64-codiert
    private String caption;
    private long gpxPointId;
}
