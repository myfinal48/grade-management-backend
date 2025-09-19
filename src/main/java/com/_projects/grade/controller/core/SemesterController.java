package com._projects.grade.controller.core;

import com._projects.grade.dto.core.SemesterDTO;
import com._projects.grade.service.core.SemesterService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("${api.prefix}/semesters")
@Tag(name = "semester-controller", description = "Endpoints for managing academic semesters")
@SecurityRequirement(name = "bearerAuth")
public class SemesterController {

        private final SemesterService semesterService;

        public SemesterController(SemesterService semesterService) {
                this.semesterService = semesterService;
        }

        @GetMapping("/by-level/{id}")
        @Operation(summary = "Get semesters by level", description = "Get all semesters that belong to the academic level with the given ID. Accessible to all authenticated users.")
        @PreAuthorize("permitAll()")
        public ResponseEntity<List<SemesterDTO>> getSemestersByLevel(
                        @PathVariable("id") @Parameter(description = "ID of the academic level", required = true) Long id) {
                List<SemesterDTO> semesters = semesterService.getSemestersByLevel(id);
                return ResponseEntity.ok(semesters);
        }

        @PostMapping
        @Operation(summary = "Create a new semester", description = "Creates a new semester associated with a specific academic level. Accessible to ADMIN and TEACHER roles.", responses = {
                        @ApiResponse(responseCode = "201", description = "Semester created successfully", content = @Content(schema = @Schema(implementation = SemesterDTO.class))),
                        @ApiResponse(responseCode = "404", description = "Associated level not found"),
                        @ApiResponse(responseCode = "400", description = "Invalid input data"),
                        @ApiResponse(responseCode = "403", description = "Forbidden, user does not have the required role")
        })
        @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
        public ResponseEntity<SemesterDTO> createSemester(
                        @Valid @RequestBody @Parameter(description = "Semester data to create", required = true) SemesterDTO semesterDTO,
                        @RequestParam @Parameter(description = "ID of the associated academic level", required = true) Long levelId) {
                SemesterDTO createdSemester = semesterService.createSemester(semesterDTO, levelId);
                return ResponseEntity.status(HttpStatus.CREATED).body(createdSemester);
        }

        @GetMapping
        @Operation(summary = "Get all semesters", description = "Returns a list of all academic semesters. Accessible to all authenticated users.", responses = {
                        @ApiResponse(responseCode = "200", description = "List of all semesters", content = @Content(mediaType = "application/json", array = @io.swagger.v3.oas.annotations.media.ArraySchema(schema = @Schema(implementation = SemesterDTO.class))))
        })
        @PreAuthorize("permitAll()")
        public ResponseEntity<List<SemesterDTO>> getAllSemesters() {
                List<SemesterDTO> semesters = semesterService.getAllSemesters();
                return ResponseEntity.ok(semesters);
        }

        @PutMapping("/{id}")
        @Operation(summary = "Update a semester", description = "Updates an existing semester's information. Accessible to ADMIN and TEACHER roles.", responses = {
                        @ApiResponse(responseCode = "200", description = "Semester updated successfully", content = @Content(schema = @Schema(implementation = SemesterDTO.class))),
                        @ApiResponse(responseCode = "404", description = "Semester or associated level not found"),
                        @ApiResponse(responseCode = "400", description = "Invalid input data"),
                        @ApiResponse(responseCode = "403", description = "Forbidden, user does not have the required role")
        })
        @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
        public ResponseEntity<SemesterDTO> updateSemester(
                        @PathVariable @Parameter(description = "ID of the semester to update", required = true) Long id,
                        @Valid @RequestBody @Parameter(description = "Updated semester data", required = true) SemesterDTO semesterDTO) {
                SemesterDTO updatedSemester = semesterService.updateSemester(id, semesterDTO);
                return ResponseEntity.ok(updatedSemester);
        }

        @GetMapping("/{id}")
        @Operation(summary = "Get a semester by ID", description = "Returns a single semester identified by its ID. Accessible to all authenticated users.", responses = {
                        @ApiResponse(responseCode = "200", description = "Semester found", content = @Content(schema = @Schema(implementation = SemesterDTO.class))),
                        @ApiResponse(responseCode = "404", description = "Semester not found")
        })
        @PreAuthorize("permitAll()")
        public ResponseEntity<SemesterDTO> getSemesterById(
                        @PathVariable @Parameter(description = "ID of the semester to retrieve", required = true) Long id) {
                SemesterDTO semesterDTO = semesterService.getSemesterById(id);
                return ResponseEntity.ok(semesterDTO);
        }

        @DeleteMapping("/{id}")
        @Operation(summary = "Delete a semester", description = "Deletes a semester by its ID. Accessible to ADMIN and TEACHER roles.", responses = {
                        @ApiResponse(responseCode = "204", description = "Semester deleted successfully"),
                        @ApiResponse(responseCode = "404", description = "Semester not found"),
                        @ApiResponse(responseCode = "403", description = "Forbidden, user does not have the required role")
        })
        @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
        public ResponseEntity<Void> deleteSemester(
                        @PathVariable @Parameter(description = "ID of the semester to delete", required = true) Long id) {
                semesterService.deleteSemester(id);
                return ResponseEntity.noContent().build();
        }

}