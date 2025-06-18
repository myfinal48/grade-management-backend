package com._projects.grade.model.core;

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

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@StartDateAfterCreatedAt
public class Semester {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Semester name is required")
    @Size(min = 2, max = 100, message = "Semester name must be between 2 and 100 characters")
    private String name;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @NotNull(message = "Start date is required")
    private LocalDate startDate;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @NotNull(message = "End date is required")
    private LocalDate endDate;
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDate createdAt;
    @ManyToOne
    @JoinColumn(name = "level_id", nullable = false)
    private Level level;

    @NotBlank(message = "University year is required")
    @Size(min = 9, max = 9, message = "University year must be in format YYYY/YYYY")
    private String universityYear;
}
