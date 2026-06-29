package com.techducat.ibedc.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

@Entity
@Table(name = "geo_district")
@Getter @Setter @NoArgsConstructor
public class GeoDistrict implements Serializable {

    @Id
    @Column(length = 50)
    private String id;

    @Column(nullable = false, length = 200)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "geo_state_id", nullable = false)
    private GeoState geoState;

    @OneToMany(mappedBy = "geoDistrict", cascade = CascadeType.ALL)
    private List<GeoLocality> localities;
}
