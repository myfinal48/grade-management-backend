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
public class ReleveNote {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long etudiantId; // À remplacer par @ManyToOne plus tard
    private Long semestreId;
    private LocalDate dateGeneration;
    private Double moyenneGenerale;

    // À compléter après intégration
    // @OneToMany(mappedBy = "releveNote")
    // private List<Note> notes;
}
