package com._projects.grade.controller.program;

import com._projects.grade.dto.program.LevelDTO;
import com._projects.grade.service.core.LevelService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/levels")
@RequiredArgsConstructor
@Tag(name = "Level Management", description = "Endpoints for managing academic levels")
public class LevelController {
    private final LevelService levelService;


    @Operation(summary = "Create a new level")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Level created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input"),
        @ApiResponse(responseCode = "404", description = "Program not found")
    })
    @PostMapping("/programs/{programId}/create-level")
    public ResponseEntity<LevelDTO> createLevel(
            @PathVariable Long programId,
            @Valid @RequestBody LevelDTO levelDTO) {
        LevelDTO createdLevel = levelService.createLevel(programId, levelDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdLevel);
    }

    @GetMapping
    @Operation(
            summary = "Get all levels",
            description = "Retrieve a list of all available levels."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Successfully retrieved levels"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<List<LevelDTO>> getAllLevels() {
        List<LevelDTO> levels = levelService.getAllLevels();
        return ResponseEntity.ok(levels);
    }

    @PutMapping("/{levelId}")
    @Operation(
            summary = "Update a level",
            description = "Update an existing level using its ID and new level details."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Successfully updated the level"),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Insufficient permissions to update the level"),
            @ApiResponse(responseCode = "404", description = "Level not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<LevelDTO> updateLevel(
            @Parameter(description = "ID of the level to update", required = true)
            @PathVariable("levelId") Long levelId,
            @Parameter(description = "Updated level details", required = true)
            @Valid @RequestBody LevelDTO levelDTO) {

        LevelDTO updatedLevel = levelService.updateLevel(levelId, levelDTO);
        return ResponseEntity.ok(updatedLevel);
    }

    @GetMapping("/{levelId}")
    @Operation(
            summary = "Get level by ID",
            description = "Retrieve a specific level using its unique identifier."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Successfully retrieved the level"),
            @ApiResponse(responseCode = "400", description = "Invalid level ID provided"),
            @ApiResponse(responseCode = "404", description = "Level not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<LevelDTO> getLevelById(
            @PathVariable @Parameter(description = "ID of the level to retrieve", required = true) Long id) {

        LevelDTO level = levelService.getLevelById(id);
        return ResponseEntity.ok(level);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a level")
    public ResponseEntity<Void> deleteLevel(@PathVariable Long id) {
        levelService.deleteLevel(id);
        return ResponseEntity.noContent().build();
    }







}