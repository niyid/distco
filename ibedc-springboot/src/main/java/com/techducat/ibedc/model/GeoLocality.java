package com.techducat.ibedc.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

@Entity
@Table(name = "geo_locality")
@Getter @Setter @NoArgsConstructor
public class GeoLocality implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "geo_district_id", nullable = false)
    private GeoDistrict geoDistrict;

    @OneToMany(mappedBy = "geoLocality", cascade = CascadeType.ALL)
    private List<GeoCommunity> communities;
}
