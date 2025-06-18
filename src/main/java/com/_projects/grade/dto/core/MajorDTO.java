package com._projects.grade.dto.core;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MajorDTO {
    @Schema(hidden = true)
    private Long id;
    @NotBlank(message = "Major name is required")
    @Size(min = 2, max = 100, message = "Major name must be between 2 and 100 characters")
    private String name;
    @NotBlank(message = "Major description is required")
    @Size(min = 10, max = 300, message = "Description must be between 10 and 300 characters")
    private String description;
}
