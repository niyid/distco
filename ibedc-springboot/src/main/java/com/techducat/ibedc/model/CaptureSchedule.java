package com.techducat.ibedc.model;

import com.techducat.ibedc.values.CaptureType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "capture_schedule")
@Inheritance(strategy = InheritanceType.JOINED)
@Getter @Setter @NoArgsConstructor
public class CaptureSchedule implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 300)
    private String description;

    private LocalDate startDate;
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CaptureType captureType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "geo_district_id", nullable = false)
    private GeoDistrict geoDistrict;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "capture_schedule_agents",
        joinColumns = @JoinColumn(name = "schedule_id"),
        inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private List<AppUser> assignedAgents;

    @OneToMany(mappedBy = "captureSchedule", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CaptureScheduleItem> scheduleItems;
}
