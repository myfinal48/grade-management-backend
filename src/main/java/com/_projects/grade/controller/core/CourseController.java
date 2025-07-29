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

  @GetMapping
  @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STUDENT')")
  public ResponseEntity<List<CourseResponseData>> getAllCourses() throws Exception {
    List<CourseResponseData> courses = courseService.getAllCourses().stream().map(CourseMapper::toCourseResponseData).toList();
    return ResponseEntity.ok(courses);
  }

  @GetMapping("/{id}")
  @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STUDENT')")
  public ResponseEntity<CourseResponseData> getCourseById(@PathVariable Long id) throws Exception {
    Course course = courseService.getCourseById(id);
    return ResponseEntity.ok(CourseMapper.toCourseResponseData(course));
  }

  @PostMapping
  public ResponseEntity<CourseResponseData> createCourse(@RequestBody @Valid CourseRequestData data) throws Exception {
    Course course = courseService.createCourse(data);
    return ResponseEntity.ok(CourseMapper.toCourseResponseData(course));
  }

  @PutMapping("/{id}")
  public ResponseEntity<CourseResponseData> updateCourse(@PathVariable Long id, @RequestBody @Valid CourseRequestData data)throws Exception {
    Course course = courseService.updateCourse(id, data);
    return ResponseEntity.ok(CourseMapper.toCourseResponseData(course));
  }

  @PutMapping("/{courseId}/assign/{teacherId}")
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<CourseResponseData> assignTeacherToCourse(@PathVariable Long courseId, @PathVariable Long teacherId) throws Exception {
    Course course = courseService.assignTeacherToCourse(courseId, teacherId);
    return ResponseEntity.ok(CourseMapper.toCourseResponseData(course));
  }

  @GetMapping("/teacher/{id}")
  @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STUDENT')")
  public ResponseEntity<List<CourseResponseData>> getCoursesByTeacherId(@PathVariable Long id) throws Exception {
    List<CourseResponseData> courses = courseService.getCoursesByTeacherId(id).stream().map(CourseMapper::toCourseResponseData).toList();
    return ResponseEntity.ok(courses);
  }

  @DeleteMapping("/{id}")
  public void deleteCourse(@PathVariable Long id) throws Exception {
    courseService.deleteCourse(id);
  }
}
