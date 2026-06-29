package com.techducat.ibedc.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

/** POST body from the Android street-mapper app – replaces StreetMappingAction fields */
@Data
public class SaveStreetMappingRequest {

    @NotNull private Long scheduleItemId;
    @NotNull private Long agentId;

    /** "_"-delimited "lat,lon" pairs e.g. "6.5244,3.3792_6.5246,3.3795" */
    private String points;

    private Double distanceKms;
    private Integer maxHouseNumber;

    private String firstPoleId;
    private Double firstPoleLat;
    private Double firstPoleLon;

    private String lastPoleId;
    private Double lastPoleLat;
    private Double lastPoleLon;

    private String firstTransformerId;
    private Double firstTransformerLat;
    private Double firstTransformerLon;

    private String lastTransformerId;
    private Double lastTransformerLat;
    private Double lastTransformerLon;

    /** Client-side timestamp of capture (used when offline-then-sync) */
    private LocalDateTime capturedAt;
}
