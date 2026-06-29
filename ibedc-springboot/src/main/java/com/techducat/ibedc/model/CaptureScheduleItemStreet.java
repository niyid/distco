package com.techducat.ibedc.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "capture_schedule_item_street")
@PrimaryKeyJoinColumn(name = "id")
@Getter @Setter @NoArgsConstructor
public class CaptureScheduleItemStreet extends CaptureScheduleItem {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "geo_street_id", nullable = false)
    private GeoStreet geoStreet;

    /** "_"-delimited "lat,lon" pairs recorded by the Android app */
    @Lob
    @Column(name = "street_points")
    private String streetPoints;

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
}
