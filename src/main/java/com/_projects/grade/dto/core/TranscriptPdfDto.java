package com._projects.grade.dto.core;

import lombok.*;

import java.util.List;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TranscriptPdfDto {
    private String studentName;
    private String studentId;
    private String program;
    private String level;
    private List<GradeDto> grades;
    private double average;

    private String academicYear;
    private String semester;
    private int enrolledCredits;
    private int validatedCredits;
    private int totalValidatedCredits;
    private double cumulativeAverage;
    private String appreciation;

}