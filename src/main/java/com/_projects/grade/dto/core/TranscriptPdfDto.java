package com._projects.grade.dto.core;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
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

    // Constructor
    public TranscriptPdfDto(String studentName, String studentId, String program, String level,
                            List<GradeDto> grades, double average,
                            String academicYear, String semester, int enrolledCredits,
                            int validatedCredits, int totalValidatedCredits, double cumulativeAverage,
                            String appreciation) {
        this.studentName = studentName;
        this.studentId = studentId;
        this.program = program;
        this.level = level;
        this.grades = grades;
        this.average = average;
        this.academicYear = academicYear;
        this.semester = semester;
        this.enrolledCredits = enrolledCredits;
        this.validatedCredits = validatedCredits;
        this.totalValidatedCredits = totalValidatedCredits;
        this.cumulativeAverage = cumulativeAverage;
        this.appreciation = appreciation;
    }

    // Getters with correct return types
    public String getAcademicYear() {
        return academicYear;
    }

    public String getSemester() {
        return semester;
    }

    public int getEnrolledCredits() {
        return enrolledCredits;
    }

    public int getValidatedCredits() {
        return validatedCredits;
    }

    public int getTotalValidatedCredits() {
        return totalValidatedCredits;
    }

    public double getCumulativeAverage() {
        return cumulativeAverage;
    }

    public String getAppreciation() {
        return appreciation;
    }



    // Main Getters & Setters
    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getProgram() {
        return program;
    }

    public void setProgram(String program) {
        this.program = program;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public List<GradeDto> getGrades() {
        return grades;
    }

    public void setGrades(List<GradeDto> grades) {
        this.grades = grades;
    }

    public double getAverage() {
        return average;
    }

    public void setAverage(double average) {
        this.average = average;
    }

    public void setAcademicYear(String academicYear) {
        this.academicYear = academicYear;
    }

    public void setSemester(String semester) {
        this.semester = semester;
    }

    public void setEnrolledCredits(int enrolledCredits) {
        this.enrolledCredits = enrolledCredits;
    }

    public void setValidatedCredits(int validatedCredits) {
        this.validatedCredits = validatedCredits;
    }

    public void setTotalValidatedCredits(int totalValidatedCredits) {
        this.totalValidatedCredits = totalValidatedCredits;
    }

    public void setCumulativeAverage(double cumulativeAverage) {
        this.cumulativeAverage = cumulativeAverage;
    }

    public void setAppreciation(String appreciation) {
        this.appreciation = appreciation;
    }


}