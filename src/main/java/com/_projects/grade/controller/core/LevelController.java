package com._projects.grade.controller.core;

import com._projects.grade.dto.core.LevelDTO;
import com._projects.grade.service.core.LevelService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller for managing academic levels.
 * Provides endpoints for creating, retrieving, updating, and deleting academic levels.
 */
@RestController
@RequestMapping("${api.prefix}/levels")
@RequiredArgsConstructor
@Tag(name = "level-controller", description = "APIs for managing academic levels")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
public class LevelController {

  private final LevelService levelService;

  @Operation(
          summary = "Create a new level for a major",
          description = "Creates a new academic level for the specified major. Accessible to ADMIN and TEACHER roles.",
          parameters = {
                  @Parameter(
                          name = "id",
                          description = "ID of the major to add the level to",
                          required = true,
                          example = "1"
                  )
          },
          responses = {
                  @ApiResponse(
                          responseCode = "200",
                          description = "Level created successfully",
                          content = @Content(schema = @Schema(implementation = LevelDTO.class))
                  ),
                  @ApiResponse(
                          responseCode = "400",
                          description = "Invalid input data"
                  ),
                  @ApiResponse(
                          responseCode = "404",
                          description = "Major not found"
                  )
          }
  )
  @PostMapping("/major/{id}")
  public ResponseEntity<LevelDTO> createLevel(
          @PathVariable Long id,
          @Valid @RequestBody LevelDTO levelDTO) throws Exception {
    LevelDTO created = levelService.createLevel(id, levelDTO);
    return ResponseEntity.ok(created);
  }

  @Operation(
          summary = "Get all levels",
          description = "Retrieves a list of all academic levels. Accessible to all authenticated users.",
          responses = {
                  @ApiResponse(
                          responseCode = "200",
                          description = "Levels retrieved successfully",
                          content = @Content(
                                  mediaType = "application/json",
                                  array = @io.swagger.v3.oas.annotations.media.ArraySchema(
                                          schema = @Schema(implementation = LevelDTO.class)
                                  )
                          )
                  )
          }
  )
  @PreAuthorize("permitAll()")
  @GetMapping
  public ResponseEntity<List<LevelDTO>> getAllLevels() throws Exception {
    return ResponseEntity.ok(levelService.getAllLevels());
  }

  @Operation(
          summary = "Update a level",
          description = "Updates an existing academic level. Accessible to ADMIN and TEACHER roles.",
          parameters = {
                  @Parameter(
                          name = "id",
                          description = "ID of the level to update",
                          required = true,
                          example = "1"
                  )
          },
          responses = {
                  @ApiResponse(
                          responseCode = "200",
                          description = "Level updated successfully",
                          content = @Content(schema = @Schema(implementation = LevelDTO.class))
                  ),
                  @ApiResponse(
                          responseCode = "400",
                          description = "Invalid input data"
                  ),
                  @ApiResponse(
                          responseCode = "404",
                          description = "Level not found"
                  )
          }
  )
  @PutMapping("/{id}")
  public ResponseEntity<LevelDTO> updateLevel(
          @PathVariable Long id,
          @Valid @RequestBody LevelDTO levelDTO) throws Exception {
    return ResponseEntity.ok(levelService.updateLevel(id, levelDTO));
  }

  @Operation(
          summary = "Get level by ID",
          description = "Retrieves a specific academic level by its ID. Accessible to all authenticated users.",
          parameters = {
                  @Parameter(
                          name = "id",
                          description = "ID of the level to retrieve",
                          required = true,
                          example = "1"
                  )
          },
          responses = {
                  @ApiResponse(
                          responseCode = "200",
                          description = "Level retrieved successfully",
                          content = @Content(schema = @Schema(implementation = LevelDTO.class))
                  ),
                  @ApiResponse(
                          responseCode = "404",
                          description = "Level not found"
                  )
          }
  )
  @PreAuthorize("permitAll()")
  @GetMapping("/{id}")
  public ResponseEntity<LevelDTO> getLevelById(
          @PathVariable("id") Long levelId
  ) throws Exception {
    return ResponseEntity.ok(levelService.getLevelById(levelId));
  }

  @Operation(
          summary = "Delete a level by ID",
          description = "Deletes the specified academic level. Accessible to ADMIN and TEACHER roles.",
          parameters = {
                  @Parameter(
                          name = "id",
                          description = "ID of the level to delete",
                          required = true,
                          example = "1"
                  )
          },
          responses = {
                  @ApiResponse(
                          responseCode = "204",
                          description = "Level deleted successfully"
                  ),
                  @ApiResponse(
                          responseCode = "404",
                          description = "Level not found"
                  )
          }
  )
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteLevel(
          @PathVariable Long id
  ) throws Exception {
    levelService.deleteLevel(id);
    return ResponseEntity.noContent().build();
  }

}
