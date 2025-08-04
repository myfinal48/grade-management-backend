package com._projects.grade.controller.core;

import java.util.List;
import java.util.stream.Collectors;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com._projects.grade.dto.core.GradeRequestData;
import com._projects.grade.dto.core.GradeResponseData;
import com._projects.grade.mapper.core.GradeMapper;
import com._projects.grade.model.core.Grade;
import com._projects.grade.service.core.GradeService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * Controller for managing student grades.
 * Provides endpoints for creating, retrieving, updating, and deleting grades.
 * Access control is enforced based on user roles.
 */
@RestController
@RequestMapping("${api.prefix}/grades")
@RequiredArgsConstructor
@Tag(name = "grade-controller", description = "APIs for managing student grades")
@SecurityRequirement(name = "bearerAuth")
public class GradeController {
  private final GradeService gradeService;

  @Operation(
          summary = "Create a new grade",
          description = "Creates a new grade record. Accessible only to TEACHER role.",
          responses = {
                  @ApiResponse(
                          responseCode = "200",
                          description = "Grade created successfully",
                          content = @Content(schema = @Schema(implementation = GradeResponseData.class))
                  ),
                  @ApiResponse(
                          responseCode = "400",
                          description = "Invalid input data"
                  ),
                  @ApiResponse(
                          responseCode = "403",
                          description = "Access denied. Requires TEACHER role"
                  )
          }
  )
  @PreAuthorize("hasRole('TEACHER')")
  @PostMapping
  public ResponseEntity<GradeResponseData> createGrade(
          @Valid @RequestBody GradeRequestData gradeRequestData
  ) throws Exception {
    Grade grade = gradeService.createGrade(gradeRequestData);
    return ResponseEntity.ok(GradeMapper.toGradeResponseData(grade));
  }

  @Operation(
          summary = "Get grade by ID",
          description = "Retrieves a specific grade by its ID. Accessible to all authenticated users.",
          parameters = {
                  @Parameter(
                          name = "id",
                          description = "ID of the grade to retrieve",
                          required = true,
                          example = "1"
                  )
          },
          responses = {
                  @ApiResponse(
                          responseCode = "200",
                          description = "Grade retrieved successfully",
                          content = @Content(schema = @Schema(implementation = GradeResponseData.class))
                  ),
                  @ApiResponse(
                          responseCode = "404",
                          description = "Grade not found"
                  )
          }
  )
  @GetMapping("/{id}")
  public ResponseEntity<GradeResponseData> getGradeById(
          @PathVariable Long id
  ) throws Exception {
    Grade grade = gradeService.getGradeById(id);
    return ResponseEntity.ok(GradeMapper.toGradeResponseData(grade));
  }

  @Operation(
          summary = "Get all grades",
          description = "Retrieves a list of all grades. Accessible to all authenticated users.",
          responses = {
                  @ApiResponse(
                          responseCode = "200",
                          description = "Grades retrieved successfully",
                          content = @Content(
                                  mediaType = "application/json",
                                  array = @ArraySchema(schema = @Schema(implementation = GradeResponseData.class))
                          )
                  )
          }
  )
  @GetMapping
  public ResponseEntity<List<GradeResponseData>> getAllGrades() throws Exception {
    List<Grade> grades = gradeService.getAllGrades();
    return ResponseEntity.ok(grades.stream().map(GradeMapper::toGradeResponseData).collect(Collectors.toList()));
  }

  @Operation(
          summary = "Update a grade",
          description = "Updates an existing grade. Accessible only to TEACHER role.",
          parameters = {
                  @Parameter(
                          name = "id",
                          description = "ID of the grade to update",
                          required = true,
                          example = "1"
                  )
          },
          responses = {
                  @ApiResponse(
                          responseCode = "200",
                          description = "Grade updated successfully",
                          content = @Content(schema = @Schema(implementation = GradeResponseData.class))
                  ),
                  @ApiResponse(
                          responseCode = "400",
                          description = "Invalid input data"
                  ),
                  @ApiResponse(
                          responseCode = "403",
                          description = "Access denied. Requires TEACHER role"
                  ),
                  @ApiResponse(
                          responseCode = "404",
                          description = "Grade not found"
                  )
          }
  )
  @PutMapping("/{id}")
  @PreAuthorize("hasRole('TEACHER')")
  public ResponseEntity<GradeResponseData> updateGrade(
          @PathVariable Long id,
          @Valid @RequestBody GradeRequestData gradeRequestData
  ) throws Exception {
    Grade grade = gradeService.updateGrade(id, gradeRequestData);
    return ResponseEntity.ok(GradeMapper.toGradeResponseData(grade));
  }

  @Operation(
          summary = "Delete a grade",
          description = "Deletes a grade by ID. Accessible to ADMIN and TEACHER roles.",
          parameters = {
                  @Parameter(
                          name = "id",
                          description = "ID of the grade to delete",
                          required = true,
                          example = "1"
                  )
          },
          responses = {
                  @ApiResponse(
                          responseCode = "204",
                          description = "Grade deleted successfully"
                  ),
                  @ApiResponse(
                          responseCode = "403",
                          description = "Access denied. Requires ADMIN or TEACHER role"
                  ),
                  @ApiResponse(
                          responseCode = "404",
                          description = "Grade not found"
                  )
          }
  )
  @DeleteMapping("/{id}")
  @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
  public ResponseEntity<Void> deleteGrade(
          @PathVariable Long id
  ) throws Exception {
    gradeService.deleteGrade(id);
    return ResponseEntity.noContent().build();
  }

  @Operation(
          summary = "Get grades by student ID",
          description = "Retrieves all grades for a specific student. Accessible to all authenticated users.",
          parameters = {
                  @Parameter(
                          name = "id",
                          description = "ID of the student",
                          required = true,
                          example = "1"
                  )
          },
          responses = {
                  @ApiResponse(
                          responseCode = "200",
                          description = "Grades retrieved successfully",
                          content = @Content(
                                  mediaType = "application/json",
                                  array = @ArraySchema(schema = @Schema(implementation = GradeResponseData.class))
                          )
                  )
          }
  )
  @GetMapping("/student/{id}")
  public ResponseEntity<List<GradeResponseData>> getGradesByStudentId(
          @PathVariable Long id
  ) throws Exception {
    List<Grade> grades = gradeService.getGradesByStudentId(id);
    return ResponseEntity.ok(grades.stream().map(GradeMapper::toGradeResponseData).collect(Collectors.toList()));
  }

  @Operation(
          summary = "Get grades by teacher ID",
          description = "Retrieves all grades assigned by a specific teacher. Accessible to all authenticated users.",
          parameters = {
                  @Parameter(
                          name = "id",
                          description = "ID of the teacher",
                          required = true,
                          example = "1"
                  )
          },
          responses = {
                  @ApiResponse(
                          responseCode = "200",
                          description = "Grades retrieved successfully",
                          content = @Content(
                                  mediaType = "application/json",
                                  array = @ArraySchema(schema = @Schema(implementation = GradeResponseData.class))
                          )
                  )
          }
  )
  @GetMapping("/teacher/{id}")
  public ResponseEntity<List<GradeResponseData>> getGradesByTeacherId(
          @PathVariable Long id
  ) throws Exception {
    List<Grade> grades = gradeService.getGradesByTeacherId(id);
    return ResponseEntity.ok(grades.stream().map(GradeMapper::toGradeResponseData).collect(Collectors.toList()));
  }
}
