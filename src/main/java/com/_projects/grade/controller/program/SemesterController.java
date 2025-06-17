package com._projects.grade.controller.program;

import com._projects.grade.dto.program.SemesterDTO;
import com._projects.grade.service.core.SemesterService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/semesters")
@Tag(name = "Semester Management", description = "Endpoints for managing academic semesters")
public class SemesterController {

    private final SemesterService semesterService;

    public SemesterController(SemesterService semesterService) {
        this.semesterService = semesterService;
    }

    @PostMapping("/create-semester")
    @Operation(summary = "Create a new semester",
            description = "Creates a new semester associated with a specific academic level",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Semester created successfully",
                            content = @Content(schema = @Schema(implementation = SemesterDTO.class))),
                    @ApiResponse(responseCode = "404", description = "Associated level not found"),
                    @ApiResponse(responseCode = "400", description = "Invalid input data")
            })
    public ResponseEntity<SemesterDTO> createSemester(
            @RequestBody @Parameter(description = "Semester data to create", required = true) SemesterDTO semesterDTO,
            @RequestParam @Parameter(description = "ID of the associated academic level", required = true) Long levelId) {
        SemesterDTO createdSemester = semesterService.createSemester(semesterDTO, levelId);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdSemester);
    }

    @GetMapping("/getAll")
    @Operation(summary = "Get all semesters",
            description = "Returns a list of all academic semesters",
            responses = {
                    @ApiResponse(responseCode = "200", description = "List of all semesters",
                            content = @Content(schema = @Schema(implementation = SemesterDTO.class)))
            })
    public ResponseEntity<List<SemesterDTO>> getAllSemesters() {
        List<SemesterDTO> semesters = semesterService.getAllSemesters();
        return ResponseEntity.ok(semesters);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a semester",
            description = "Updates an existing semester's information",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Semester updated successfully",
                            content = @Content(schema = @Schema(implementation = SemesterDTO.class))),
                    @ApiResponse(responseCode = "404", description = "Semester or associated level not found"),
                    @ApiResponse(responseCode = "400", description = "Invalid input data")
            })
    public ResponseEntity<SemesterDTO> updateSemester(
            @PathVariable @Parameter(description = "ID of the semester to update", required = true) Long id,
            @RequestBody @Parameter(description = "Updated semester data", required = true) SemesterDTO semesterDTO) {
        SemesterDTO updatedSemester = semesterService.updateSemester(id, semesterDTO);
        return ResponseEntity.ok(updatedSemester);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a semester by ID",
            description = "Returns a single semester identified by its ID",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Semester found",
                            content = @Content(schema = @Schema(implementation = SemesterDTO.class))),
                    @ApiResponse(responseCode = "404", description = "Semester not found")
            })
    public ResponseEntity<SemesterDTO> getSemesterById(
            @PathVariable @Parameter(description = "ID of the semester to retrieve", required = true) Long id) {
        SemesterDTO semesterDTO = semesterService.getSemesterById(id);
        return ResponseEntity.ok(semesterDTO);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a semester",
            description = "Deletes a semester by its ID",
            responses = {
                    @ApiResponse(responseCode = "204", description = "Semester deleted successfully"),
                    @ApiResponse(responseCode = "404", description = "Semester not found")
            })
    public ResponseEntity<Void> deleteSemester(
            @PathVariable @Parameter(description = "ID of the semester to delete", required = true) Long id) {
        semesterService.deleteSemester(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/by-level/{levelId}")
    @Operation(summary = "Get semesters by academic level",
            description = "Returns all semesters associated with a specific academic level",
            responses = {
                    @ApiResponse(responseCode = "200", description = "List of semesters for the level",
                            content = @Content(schema = @Schema(implementation = SemesterDTO.class))),
                    @ApiResponse(responseCode = "404", description = "Academic level not found")
            })
    public ResponseEntity<List<SemesterDTO>> getSemestersByLevel(
            @PathVariable @Parameter(description = "ID of the academic level", required = true) Long levelId) {
        List<SemesterDTO> semesters = semesterService.getSemestersByLevel(levelId);
        return ResponseEntity.ok(semesters);
    }





}