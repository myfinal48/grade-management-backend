package com._projects.grade.controller.core;

import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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

import com._projects.grade.dto.core.CourseRequestData;
import com._projects.grade.dto.core.CourseResponseData;
import com._projects.grade.model.core.Course;
import com._projects.grade.service.core.CourseService;
import com._projects.grade.mapper.core.CourseMapper;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * Controller for managing course-related operations.
 * Provides CRUD endpoints for courses, accessible only to users with ADMIN role.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("${api.prefix}/courses")
@Tag(name = "course-controller", description = "APIs for managing academic courses")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
public class CourseController {
  private final CourseService courseService;

  @Operation(
      summary = "Get all courses",
      description = "Retrieves a list of all available courses. Accessible to ADMIN, TEACHER, and STUDENT roles.",
      responses = {
          @ApiResponse(responseCode = "200", description = "Successfully retrieved list of courses",
                     content = @Content(mediaType = "application/json",
                     schema = @Schema(implementation = CourseResponseData.class, type = "array")))
      })
  @GetMapping
  @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STUDENT')")
  public ResponseEntity<List<CourseResponseData>> getAllCourses() {
    List<CourseResponseData> courses = courseService.getAllCourses().stream()
        .map(CourseMapper::toCourseResponseData)
        .toList();
    return ResponseEntity.ok(courses);
  }

  @Operation(
      summary = "Get course by ID",
      description = "Retrieves a specific course by its unique identifier. Accessible to ADMIN, TEACHER, and STUDENT roles.",
      responses = {
          @ApiResponse(responseCode = "200", description = "Successfully retrieved the course",
                     content = @Content(schema = @Schema(implementation = CourseResponseData.class))),
          @ApiResponse(responseCode = "404", description = "Course not found")
      })
  @GetMapping("/{id}")
  @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STUDENT')")
  public ResponseEntity<CourseResponseData> getCourseById(
      @Parameter(description = "ID of the course to be retrieved", required = true)
      @PathVariable Long id) {
    Course course = courseService.getCourseById(id);
    return ResponseEntity.ok(CourseMapper.toCourseResponseData(course));
  }

  @Operation(
      summary = "Create a new course",
      description = "Creates a new course with the provided details. Accessible only to ADMIN role.",
      responses = {
          @ApiResponse(responseCode = "200", description = "Course created successfully",
                     content = @Content(schema = @Schema(implementation = CourseResponseData.class))),
          @ApiResponse(responseCode = "400", description = "Invalid input data")
      })
  @PostMapping
  public ResponseEntity<CourseResponseData> createCourse(
      @io.swagger.v3.oas.annotations.parameters.RequestBody(
          description = "Course details to be created",
          required = true,
          content = @Content(schema = @Schema(implementation = CourseRequestData.class)))
      @RequestBody @Valid CourseRequestData data) {
    Course course = courseService.createCourse(data);
    return ResponseEntity.ok(CourseMapper.toCourseResponseData(course));
  }

  @Operation(
      summary = "Update an existing course",
      description = "Updates the details of an existing course. Accessible only to ADMIN role.",
      responses = {
          @ApiResponse(responseCode = "200", description = "Course updated successfully",
                     content = @Content(schema = @Schema(implementation = CourseResponseData.class))),
          @ApiResponse(responseCode = "400", description = "Invalid input data"),
          @ApiResponse(responseCode = "404", description = "Course not found")
      })
  @PutMapping("/{id}")
  public ResponseEntity<CourseResponseData> updateCourse(
      @Parameter(description = "ID of the course to be updated", required = true)
      @PathVariable Long id,
      @io.swagger.v3.oas.annotations.parameters.RequestBody(
          description = "Updated course details",
          required = true,
          content = @Content(schema = @Schema(implementation = CourseRequestData.class)))
      @RequestBody @Valid CourseRequestData data) {
    Course course = courseService.updateCourse(id, data);
    return ResponseEntity.ok(CourseMapper.toCourseResponseData(course));
  }

  @Operation(
      summary = "Assign teacher to course",
      description = "Assigns a teacher to a specific course. Accessible only to ADMIN role.",
      responses = {
          @ApiResponse(responseCode = "200", description = "Teacher assigned to course successfully",
                     content = @Content(schema = @Schema(implementation = CourseResponseData.class))),
          @ApiResponse(responseCode = "404", description = "Course or Teacher not found")
      })
  @PutMapping("/{courseId}/assign/{teacherId}")
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<CourseResponseData> assignTeacherToCourse(
      @Parameter(description = "ID of the course", required = true)
      @PathVariable Long courseId,
      @Parameter(description = "ID of the teacher to assign", required = true)
      @PathVariable Long teacherId) {
    Course course = courseService.assignTeacherToCourse(courseId, teacherId);
    return ResponseEntity.ok(CourseMapper.toCourseResponseData(course));
  }

  @Operation(
      summary = "Get courses by teacher ID",
      description = "Retrieves all courses assigned to a specific teacher. Accessible to ADMIN, TEACHER, and STUDENT roles.",
      responses = {
          @ApiResponse(responseCode = "200", description = "Successfully retrieved courses",
                     content = @Content(mediaType = "application/json",
                     schema = @Schema(implementation = CourseResponseData.class, type = "array"))),
          @ApiResponse(responseCode = "404", description = "Teacher not found")
      })
  @GetMapping("/teacher/{id}")
  @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STUDENT')")
  public ResponseEntity<List<CourseResponseData>> getCoursesByTeacherId(
      @Parameter(description = "ID of the teacher", required = true)
      @PathVariable Long id) {
    List<CourseResponseData> courses = courseService.getCoursesByTeacherId(id).stream()
        .map(CourseMapper::toCourseResponseData)
        .toList();
    return ResponseEntity.ok(courses);
  }

  @Operation(
      summary = "Delete a course",
      description = "Deletes a course by its ID. Accessible only to ADMIN role.",
      responses = {
          @ApiResponse(responseCode = "200", description = "Course deleted successfully"),
          @ApiResponse(responseCode = "404", description = "Course not found")
      })
  @DeleteMapping("/{id}")
  public void deleteCourse(
      @Parameter(description = "ID of the course to be deleted", required = true)
      @PathVariable Long id) {
    courseService.deleteCourse(id);
  }
}
