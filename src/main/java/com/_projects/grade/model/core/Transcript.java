package com._projects.grade.model.core;

import com._projects.grade.dto.core.GradeDto;
import jakarta.persistence.*;
import lombok.Data;

import java.util.List;

@Entity
@Data
public class Transcript {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ElementCollection
    @CollectionTable(
            name = "transcript_grades",
            joinColumns = @JoinColumn(name = "transcript_id")
    )
    private List<GradeDto> grades;

    private String studentName;
    private String studentId;
    private String program;
    private String level;
    private String academicYear;
    private String semester;

    private double average;
    private int enrolledCredits;
    private int validatedCredits;

    private String appreciation;
}