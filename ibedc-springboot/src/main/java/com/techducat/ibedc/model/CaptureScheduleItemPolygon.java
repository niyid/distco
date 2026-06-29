package com.techducat.ibedc.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "capture_schedule_item_polygon")
@PrimaryKeyJoinColumn(name = "id")
@Getter @Setter @NoArgsConstructor
public class CaptureScheduleItemPolygon extends CaptureScheduleItem {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "geo_polygon_id")
    private GeoPolygon geoPolygon;
}
