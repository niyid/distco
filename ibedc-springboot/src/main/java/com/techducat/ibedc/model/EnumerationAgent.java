package com.techducat.ibedc.model;

import com.techducat.ibedc.values.CaptureType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Entity
@Table(name = "enumeration_agent")
@Getter @Setter @NoArgsConstructor
public class EnumerationAgent implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String fullName;

    @Column(length = 20)
    private String phoneNumber;

    @Column(length = 50)
    private String status; // ENABLED, DISABLED

    @Enumerated(EnumType.STRING)
    private CaptureType captureType;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "app_user_id", unique = true)
    private AppUser appUser;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "enumeration_area_id")
    private GeoDistrict enumerationArea;
}
