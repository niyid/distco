package com.techducat.ibedc.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

@Entity
@Table(name = "cbt_question")
@Getter @Setter @NoArgsConstructor
public class CbtQuestion implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 1000)
    private String questionText;

    private Integer marks;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cbt_id", nullable = false)
    private Cbt cbt;

    @OneToMany(mappedBy = "cbtQuestion", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CbtOption> options;
}
