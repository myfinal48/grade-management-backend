package com._projects.grade.dto.core;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
public class
GradeDto {
    private String courseCode;
    private String subject;
    private String courseTitle;
    private double grade;
    private int credits;

    public GradeDto(String courseCode, String subject, double grade, int credits) {
        this.courseCode = courseCode;
        this.subject = subject;
        this.grade = grade;
        this.credits = credits;
    }
}