package com.techducat.ibedc.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "capture_schedule_item_customer")
@PrimaryKeyJoinColumn(name = "id")
@Getter @Setter @NoArgsConstructor
public class CaptureScheduleItemCustomer extends CaptureScheduleItem {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "geo_address_id")
    private GeoStreetAddress geoAddress;
}
