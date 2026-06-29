package com.techducat.ibedc.model;

import com.techducat.ibedc.values.*;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDate;

@Entity
@Table(name = "customer_enumeration")
@Getter @Setter @NoArgsConstructor
public class CustomerEnumeration implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate regDate;

    private String accountNumber;
    private String customerName;
    private String nameOnBill;
    private String phoneNumber;
    private String emailAddress;
    private Long formNumber;

    @Enumerated(EnumType.STRING)
    private CustomerType customerType;

    @Enumerated(EnumType.STRING)
    private MeterType meterType;

    @Enumerated(EnumType.STRING)
    private MeterStatus meterStatus;

    @Enumerated(EnumType.STRING)
    private SupplyType supplyType;

    private String meterNumber;
    private Double meterReading;
    private Double averageDailyHourSupply;
    private Boolean serviceLineHasJoints;
    private Boolean serviceLineVisible;

    private Double latitude;
    private Double longitude;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "geo_street_address_id")
    private GeoStreetAddress geoAddress;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "current_pole_id")
    private ElectricPole currentPole;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "previous_pole_id")
    private ElectricPole previousPole;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recorded_by_id")
    private AppUser recordedBy;

    @Lob
    private byte[] customerPhoto;
}
