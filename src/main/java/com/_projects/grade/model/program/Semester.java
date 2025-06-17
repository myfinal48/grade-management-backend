package com._projects.grade.model.program;

import com._projects.grade.utils.StartDateAfterCreatedAt;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * Entity representing an academic semester within a specific level.
 * A semester is a period of study (e.g., Fall, Spring) within an academic year.
 */
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@StartDateAfterCreatedAt
public class Semester {

    /**
     * Unique identifier for the semester.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Name of the semester (e.g., "Fall 2023", "Spring 2024").
     * Must not be blank and should be between 2 and 100 characters.
     */
    @NotBlank(message = "Semester name is required")
    @Size(min = 2, max = 100, message = "Semester name must be between 2 and 100 characters")
    private String name;

    /**
     * The date when the semester begins.
     */
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @NotNull(message = "Start date is required")
    private LocalDate startDate;

    /**
     * The date when the semester ends.
     */
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @NotNull(message = "End date is required")
    private LocalDate endDate;

    /**
     * Timestamp when this semester record was created.
     * This field is automatically set and cannot be updated.
     */
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDate createdAt;

    /**
     * The academic level to which this semester belongs.
     * Many semesters can belong to one level (e.g., Year 1 may have Fall and Spring semesters).
     */
    @ManyToOne
    @JoinColumn(name = "level_id", nullable = false)
    private Level level;
}
