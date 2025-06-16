package com._projects.grade.controller.program;

import com._projects.grade.dto.program.ProgramDTO;
import com._projects.grade.service.core.ProgramService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/programs")
@Tag(name = "Program Management", description = "Endpoints for managing academic programs")
public class ProgramController {

    private final ProgramService programService;

    public ProgramController(ProgramService programService) {
        this.programService = programService;
    }

    @PostMapping
    /**
     * Create a new academic program.
     * @param programDTO The details of the program to create.
     * @return The created program DTO.
     */
    @Operation(summary = "Create a new program", description = "Adds a new academic program to the system")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Program created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data")
    })
    public ResponseEntity<ProgramDTO> createProgram(
            @Parameter(
                description = "Program to be created",
                required = true,
                schema = @Schema(implementation = ProgramDTO.class)
            )
            @Valid @RequestBody ProgramDTO programDTO) {
        
        ProgramDTO createdProgram = programService.createProgram(programDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdProgram);
    }
}