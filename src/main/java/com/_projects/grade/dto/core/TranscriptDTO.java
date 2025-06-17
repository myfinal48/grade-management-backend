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
public class TranscriptDTO {
    // Informations étudiant
    private String name;
    private String registerNumber;
    private String major;
    private String level;
    private String universityYear;
    private String semester;

    // Notes
    private List<MockGradeDTO> grades;

    // Résultats semestre
    private Integer creditsRegistered;
    private Integer creditsValid;
    private Double averageGenerale;
    private String generalMention;
    private String result;

    // Résultats cumulatifs
    private Integer totalCreditsValid;
    private Double cumulativeAverage;

    // Appréciation
    private String appreciation;
    private String signatureResponsible;
    private LocalDate signatureDate;

    // Référence
    private String reference;

}
