package com.techducat.ibedc.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Entity
@Table(name = "geo_polygon")
@Getter @Setter @NoArgsConstructor
public class GeoPolygon implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Serialised WKT or "_"-delimited lat,lon pairs matching legacy format */
    @Lob
    @Column(name = "polygon_points")
    private String polygonPoints;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "geo_district_id", nullable = false)
    private GeoDistrict geoDistrict;
}
