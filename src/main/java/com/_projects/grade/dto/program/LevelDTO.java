package com._projects.grade.dto.program;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object for Level information.
 * Used for transferring level data between client and server without exposing entity relationships.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LevelDTO {
    /**
     * Unique identifier for the level.
     * Hidden in Swagger documentation during creation operations.
     */
    @Schema(hidden = true)
    private Long id;

    /**
     * Name of the academic level (e.g., "First Year", "Sophomore").
     */
    @NotBlank(message = "Level name is required")
    @Size(min = 2, max = 100, message = "Level name must be between 2 and 100 characters")
    private String name;

    /**
     * Foreign key reference to the associated Program.
     * Used to establish the relationship between Level and Program.
     */
    @Schema(hidden = true)
    @NotNull(message = "Program ID is required")
    private Long programId;

    @Schema(description = "Name of the associated program", accessMode = Schema.AccessMode.READ_ONLY)
    private String programName;
}

