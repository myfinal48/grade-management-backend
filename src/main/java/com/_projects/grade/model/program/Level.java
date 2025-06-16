package com._projects.grade.model.program;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * Entity representing an academic level within a program.
 * A level typically corresponds to a year or stage of study (e.g., First Year, Second Year).
 */
@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Level {

    /**
     * Unique identifier for the level.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Name of the academic level.
     * Must not be blank and should be between 2 and 100 characters.
     * Examples: "First Year", "Sophomore", "Master's Level 1"
     */
    @NotBlank(message = "Level name is required")
    @Size(min = 2, max = 100, message = "Level name must be between 2 and 100 characters")
    private String name;

    /**
     * The program to which this level belongs.
     * Many levels can belong to one program (e.g., a Computer Science program may have levels 1-4).
     * This field cannot be null, ensuring every level is associated with a program.
     */
    @ManyToOne
    @JoinColumn(name = "program_id", nullable = false)
    private Program program;

    /**
     * Collection of semesters associated with this level.
     * A level can have multiple semesters (e.g., Fall, Spring).
     * The relationship is bidirectional, with Level being the parent entity.
     * When a level is deleted, all its associated semesters are also removed.
     */
    @OneToMany(mappedBy = "level", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Semester> semesters = new ArrayList<>();
}
