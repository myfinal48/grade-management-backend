package com._projects.grade.dto.core;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SemesterDTO {
    @Schema(hidden = true)
    private Long id;
    @NotBlank(message = "Semester name is required")
    @Size(min = 2, max = 100, message = "Semester name must be between 2 and 100 characters")
    private String name;
    @JsonFormat(pattern = "yyyy-MM-dd")
    @NotNull(message = "Start date is required")
    private LocalDate startDate;
    @NotNull(message = "End date is required")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;
    @Schema(hidden = true)
    private LocalDate createdAt;
    @Schema(description = "ID of the associated academic level", hidden = true)
    private Long levelId;
    @Schema(description = "Name of the associated academic level", accessMode = Schema.AccessMode.READ_ONLY, hidden = true)
    private String levelName;
    @Schema(description = "Année universitaire du semestre")
    private String universityYear;
}
