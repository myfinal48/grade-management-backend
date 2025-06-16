package com._projects.grade.dto.core;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ReleveNoteDTO {
    // Informations étudiant
    private String nom;
    private String matricule;
    private String filiere;
    private String niveau;
    private String anneeUniversitaire;
    private String semestre;

    // Notes
    private List<MockNoteDto> notes;

    // Résultats semestre
    private Integer creditsInscrits;
    private Integer creditsValides;
    private Double moyenneGenerale;
    private String mentionGenerale;
    private String resultat;

    // Résultats cumulatifs
    private Integer totalCreditsValides;
    private Double moyenneCumulative;

    // Appréciation
    private String appreciation;
    private String signatureResponsable;
    private LocalDate dateSignature;

    // Référence
    private String reference;

    public ReleveNoteDTO(String s, String informatique, String s1, String s2, LocalDate now, Double moyenneGenerale, List<MockNoteDto> notesDto, String mention, String resultat) {

    }
}
