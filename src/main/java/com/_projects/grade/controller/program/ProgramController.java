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
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/v1/programs")
@Tag(name = "Program Management", description = "Endpoints for managing academic programs")
public class ProgramController {

    private final ProgramService programService;

    public ProgramController(ProgramService programService) {
        this.programService = programService;
    }

    @PostMapping("/create")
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

    /**
     * Get all programs.
     * @return List of all programs.
     */
    @Operation(summary = "Get all programs", description = "Retrieves a list of all academic programs")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Programs retrieved successfully")
    })
    @GetMapping
    public ResponseEntity<List<ProgramDTO>> getAllPrograms() {
        List<ProgramDTO> programs = programService.getAllPrograms();
        return ResponseEntity.ok(programs);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Retrieve a program by its ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Program not found",
                    content = @Content(schema = @Schema(implementation = ProgramDTO.class))),
            @ApiResponse(responseCode = "404", description = "Program not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<ProgramDTO> getProgramById(
            @Parameter(
                    name = "id",
                    description = "ID of the program to retrieve",
                    required = true,
                    example = "1",
                    schema = @Schema(type = "integer", format = "int64")
            )
            @PathVariable("id") Long programId) {

        ProgramDTO program = programService.getProgramById(programId);
        return ResponseEntity.ok(program);
    }
}