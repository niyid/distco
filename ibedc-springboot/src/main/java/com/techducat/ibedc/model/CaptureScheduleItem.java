package com.techducat.ibedc.model;

import com.techducat.ibedc.values.CaptureStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Table(name = "capture_schedule_item")
@Inheritance(strategy = InheritanceType.JOINED)
@Getter @Setter @NoArgsConstructor
public class CaptureScheduleItem implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private CaptureStatus captureStatus;

    private LocalDateTime verificationDate;
    private LocalDateTime completionDate;

    @Column(length = 500)
    private String skipReason;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "capture_schedule_id", nullable = false)
    private CaptureSchedule captureSchedule;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "schedule_agent_id")
    private AppUser scheduleAgent;
}
