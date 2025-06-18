package com._projects.grade.controller.core;

import com._projects.grade.dto.core.LevelDTO;
import com._projects.grade.dto.core.MajorDTO;
import com._projects.grade.service.core.LevelService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/levels")
@RequiredArgsConstructor
@Tag(name = "Level Management", description = "Operations related to academic levels")
public class LevelController {

    private final LevelService levelService;

    @PostMapping("/major/{majorId}")
    @Operation(
            summary = "Create a new level for a major",
            description = "Adds a new level to the specified major if it does not already exist"
    )
    public ResponseEntity<LevelDTO> createLevel(
            @PathVariable Long majorId,
            @Valid @RequestBody LevelDTO levelDTO) {
        LevelDTO created = levelService.createLevel(majorId, levelDTO);
        return ResponseEntity.ok(created);
    }

    @GetMapping
    @Operation(
            summary = "Get all levels",
            description = "Returns a list of all academic levels"
    )
    public ResponseEntity<List<LevelDTO>> getAllLevels() {
        return ResponseEntity.ok(levelService.getAllLevels());
    }


    @PutMapping("/major/{majorId}/level/{levelId}")
    @Operation(
            summary = "Update a level",
            description = "Updates the specified level associated with a given major"
    )
    public ResponseEntity<LevelDTO> updateLevel(
            @PathVariable Long majorId,
            @PathVariable Long levelId,
            @Valid @RequestBody LevelDTO levelDTO) {
        return ResponseEntity.ok(levelService.updateLevel(majorId, levelId, levelDTO));
    }

    @GetMapping("/{levelId}")
    @Operation(
            summary = "Get level by ID",
            description = "Fetches the level details by its ID"
    )
    public ResponseEntity<LevelDTO> getLevelById(@PathVariable Long levelId) {
        return ResponseEntity.ok(levelService.getLevelById(levelId));
    }

    @DeleteMapping("/{levelId}")
    @Operation(
            summary = "Delete a level by ID",
            description = "Deletes the specified level if it exists, and returns the deleted level's details"
    )
    public ResponseEntity<LevelDTO> deleteLevel(
            @PathVariable Long levelId) {
        LevelDTO deletedLevel = levelService.deleteLevel(levelId);
        return ResponseEntity.ok(deletedLevel);
    }

}
