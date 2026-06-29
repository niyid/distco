package com.techducat.ibedc.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "capture_schedule_item_address")
@PrimaryKeyJoinColumn(name = "id")
@Getter @Setter @NoArgsConstructor
public class CaptureScheduleItemAddress extends CaptureScheduleItem {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "geo_street_id", nullable = false)
    private GeoStreet geoStreet;

    private String buildingNumber;
}
