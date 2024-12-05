package com.example.backend.activity.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.time.ZonedDateTime;

@Builder
@Data
public class ElevationPoint {

    //fuer die aktivitätshöhenvisualisierung
    private ZonedDateTime timestamp;
    private Double elevation;
    private Double distance; // Optional: Kann hilfreich für X-Achsen-Skalierung sein
}
