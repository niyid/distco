package com.techducat.ibedc.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Entity
@Table(name = "electric_transformer")
@Getter @Setter @NoArgsConstructor
public class ElectricTransformer implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String transformerId;

    private Double latitude;
    private Double longitude;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "geo_street_id")
    private GeoStreet geoStreet;

    @Lob
    @Column(name = "photo_data")
    private byte[] photoData;
}
