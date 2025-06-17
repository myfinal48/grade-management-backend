package com._projects.grade.controller.program;

import com._projects.grade.dto.program.LevelDTO;
import com._projects.grade.service.core.LevelService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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


}