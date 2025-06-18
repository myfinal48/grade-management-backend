package com._projects.grade.dto.core;

import com._projects.grade.model.core.Level;
import io.swagger.v3.oas.annotations.media.Schema;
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
 * Data Transfer Object for Level information.
 * Used for transferring level data between client and server without exposing entity relationships.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MajorDTO {
    @Schema(hidden = true)
    private Long id;

    /**
     * Name of the academic Major.
     * Must not be blank and should be between 2 and 100 characters.
     */
    @NotBlank(message = "Major name is required")
    @Size(min = 2, max = 100, message = "Major name must be between 2 and 100 characters")
    private String name;

    /**
     * Detailed description of the Major.
     * Must not be blank and should be between 10 and 300 characters.
     */
    @NotBlank(message = "Major description is required")
    @Size(min = 10, max = 300, message = "Description must be between 10 and 300 characters")
    private String description;

    
}
