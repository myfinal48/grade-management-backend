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




}