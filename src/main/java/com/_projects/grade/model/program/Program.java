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
 * Entity representing an academic program or major.
 * A program is a structured educational course of study (e.g., Computer Science, Business Administration).
 */
@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Program {

    /**
     * Unique identifier for the program.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Name of the academic program.
     * Must not be blank and should be between 2 and 100 characters.
     */
    @NotBlank(message = "Program name is required")
    @Size(min = 2, max = 100, message = "Program name must be between 2 and 100 characters")
    private String name;

    /**
     * Detailed description of the program.
     * Must not be blank and should be between 10 and 300 characters.
     */
    @NotBlank(message = "Program description is required")
    @Size(min = 10, max = 300, message = "Description must be between 10 and 300 characters")
    private String description;

    /**
     * Collection of academic levels associated with this program.
     * A program can have multiple levels (e.g., Year 1, Year 2, etc.).
     * The relationship is bidirectional, with Program being the parent entity.
     * When a program is deleted, all its associated levels are also removed.
     */
    @OneToMany(mappedBy = "program", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Level> levels = new ArrayList<>();
}