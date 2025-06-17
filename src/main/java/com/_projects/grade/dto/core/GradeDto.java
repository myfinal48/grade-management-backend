package com._projects.grade.dto.core;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GradeDto {
    private String courseCode;
    private String subject;
    private double grade;
    private int credits;

    // Getters
    public String getCourseCode() {
        return courseCode;
    }

    public String getSubject() {
        return subject;
    }

    public double getGrade() {
        return grade;
    }

    public int getCredits() {
        return credits;
    }

    // Setters
    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public void setGrade(double grade) {
        this.grade = grade;
    }

    public void setCredits(int credits) {
        this.credits = credits;
    }
}