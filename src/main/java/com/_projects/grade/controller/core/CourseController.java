package com._projects.grade.controller.core;

import java.util.List;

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
import com._projects.grade.model.core.Course;
import com._projects.grade.service.core.CourseService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("${api.prefix}/courses")
@PreAuthorize("hasRole('ADMIN')")
public class CourseController {
  private final CourseService courseService;

  @GetMapping
  @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STUDENT')")
  public ResponseEntity<List<Course>> getAllCourses() {
    List<Course> courses = courseService.getAllCourses();
    return ResponseEntity.ok(courses);
  }

  @GetMapping("/{id}")
  @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STUDENT')")
  public ResponseEntity<Course> getCourseById(@PathVariable Long id) throws Exception {
    Course course = courseService.getCourseById(id);
    return ResponseEntity.ok(course);
  }

  @PostMapping
  public ResponseEntity<Course> createCourse(@RequestBody @Valid CourseRequestData data) {
    Course course = courseService.createCourse(data);
    return ResponseEntity.ok(course);
  }

  @PutMapping("/{id}")
  public ResponseEntity<Course> updateCourse(@PathVariable Long id, @RequestBody @Valid CourseRequestData data) {
    Course course = courseService.updateCourse(id, data);
    return ResponseEntity.ok(course);
  }

  @PutMapping("/{courseId}/assign/{teacherId}")
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<Course> assignTeacherToCourse(@PathVariable Long courseId, @PathVariable Long teacherId) {
    Course course = courseService.assignTeacherToCourse(courseId, teacherId);
    return ResponseEntity.ok(course);
  }

  @GetMapping("/teacher/{id}")
  public ResponseEntity<List<Course>> getCoursesByTeacherId(@PathVariable Long id) {
    List<Course> courses = courseService.getCoursesByTeacherId(id);
    return ResponseEntity.ok(courses);
  }

  @DeleteMapping("/{id}")
  public void deleteCourse(@PathVariable Long id) {
    courseService.deleteCourse(id);
  }
}
