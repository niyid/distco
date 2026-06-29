package com.techducat.ibedc.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

@Entity
@Table(name = "geo_state")
@Getter @Setter @NoArgsConstructor
public class GeoState implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String stateName;

    @Column(nullable = false, length = 10)
    private String countryCode;

    @OneToMany(mappedBy = "geoState", cascade = CascadeType.ALL)
    private List<GeoDistrict> districts;
}
