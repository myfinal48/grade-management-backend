package com._projects.grade.dto.program;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object for Program information.
 * Used for transferring program data between client and server without exposing entity relationships.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProgramDTO {
    /**
     * Unique identifier for the program.
     * Hidden in Swagger documentation during creation operations.
     */
    @Schema(hidden = true)
    private Long id;

    /**
     * Name of the academic program (e.g., "Computer Science", "Business Administration").
     * Must not be blank and should be between 2 and 100 characters.
     */
    @NotBlank(message = "Program name is required")
    @Size(min = 2, max = 100, message = "Program name must be between 2 and 100 characters")
    private String name;

    /**
     * Detailed description of the program's focus, objectives, or curriculum.
     * Must not be blank and should be between 10 and 300 characters.
     */
    @NotBlank(message = "Program description is required")
    @Size(min = 10, max = 300, message = "Description must be between 10 and 300 characters")
    private String description;
}

