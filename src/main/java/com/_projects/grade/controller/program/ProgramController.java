package com._projects.grade.controller.program;

import com._projects.grade.dto.program.ProgramDTO;
import com._projects.grade.service.core.ProgramService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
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

    @GetMapping("/{programId}")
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

    /**
     * Updates an existing academic program.
     *
     * @param id The unique identifier of the program to update
     * @param programDTO The updated program data
     * @return ResponseEntity containing the updated program DTO
     *
     */
    @PutMapping("/{programId}")
    @Operation(summary = "Update an existing program")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Program successfully updated"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "404", description = "Program not found"),
            @ApiResponse(responseCode = "409", description = "Program name already exists")
    })
    public ResponseEntity<ProgramDTO> updateProgram(
            @Parameter(description = "ID of the program to update", required = true)
            @PathVariable("programId") Long programId,

            @Parameter(description = "New program data", required = true)
            @Valid @RequestBody ProgramDTO programDTO) {

        ProgramDTO updatedProgram = programService.updateProgram(programId, programDTO);
        return ResponseEntity.ok(updatedProgram);
    }

    /**
     * Deletes an academic program by its ID.
     *
     * This endpoint removes a program from the system and returns the deleted program's data.
     * If the program has associated levels or other dependencies, they will also be deleted
     * due to the cascade relationship defined in the entity.
     *
     * @param programId The unique identifier of the program to delete
     * @return ResponseEntity containing the deleted program DTO
     */
    @DeleteMapping("/{programId}")
    @Operation(summary = "Delete a program by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Program successfully deleted",
                    content = @Content(schema = @Schema(implementation = ProgramDTO.class))),
            @ApiResponse(responseCode = "404", description = "Program not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<ProgramDTO> deleteProgram(
            @Parameter(
                    name = "programId",
                    description = "ID of the program to delete",
                    required = true,
                    example = "1",
                    in = ParameterIn.PATH,
                    schema = @Schema(type = "integer", format = "int64")
            )
            @PathVariable Long programId) {

        ProgramDTO deletedProgram = programService.deleteProgram(programId);
        return ResponseEntity.ok(deletedProgram);
    }


}