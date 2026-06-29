package com.techducat.ibedc.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

@Entity
@Table(name = "geo_street")
@Getter @Setter @NoArgsConstructor
public class GeoStreet implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 300)
    private String description;

    private Integer rangeMin;
    private Integer rangeMax;
    private Double lengthKms;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "geo_community_id", nullable = false)
    private GeoCommunity geoCommunity;

    @OneToMany(mappedBy = "geoStreet", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<GeoStreetPoint> streetPoints;

    @OneToMany(mappedBy = "geoStreet", cascade = CascadeType.ALL)
    private List<GeoStreetAddress> addresses;
}
