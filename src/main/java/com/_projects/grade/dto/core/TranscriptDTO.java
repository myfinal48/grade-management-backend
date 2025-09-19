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
    
    private String name;
    private String registerNumber;
    private String major;
    private String level;
    private String universityYear;
    private String semester;

    private List<TranscriptGradeDTO> grades;

    private Integer creditsRegistered;
    private Integer creditsValid;
    private Double averageGenerale;
    private String generalMention;
    private String result;

    private Integer totalCreditsValid;
    private Double cumulativeAverage;

    private LocalDate signatureDate;

    private String reference;

}
