package com._projects.grade.dto.core;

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

    @Schema(hidden = true)
    private Long id;

    @NotBlank(message = "Level name is required")
    @Size(min = 2, max = 100, message = "Level name must be between 2 and 100 characters")
    private String name;

    @Schema(description = "ID of the associated major")
    @NotNull(message = "Major ID is required")
    private Long majorId;

    @Schema(description = "Name of the associated major", accessMode = Schema.AccessMode.READ_ONLY, hidden = true)
    private String majorName;



}

