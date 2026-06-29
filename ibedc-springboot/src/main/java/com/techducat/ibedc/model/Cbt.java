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
@Table(name = "cbt")
@Getter @Setter @NoArgsConstructor
public class Cbt implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 300)
    private String title;

    @Enumerated(EnumType.STRING)
    private CaptureType captureType;

    private LocalDate validityDateStart;
    private LocalDate validityDateEnd;

    private Integer passMark;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "creator_id")
    private AppUser creator;

    @ManyToMany
    @JoinTable(
        name = "cbt_students",
        joinColumns = @JoinColumn(name = "cbt_id"),
        inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private List<AppUser> students;

    @OneToMany(mappedBy = "cbt", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CbtQuestion> questions;
}
