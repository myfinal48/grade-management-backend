package com._projects.grade.model.core;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class Transcript {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long studentId; // À remplacer par @ManyToOne plus tard
    private Long semesterId;
    private LocalDate generationDate;
    private Double generaleAverage;

    // À compléter après intégration
    // @OneToMany(mappedBy = "transcript")
    // private List<Grade> grade;
}
