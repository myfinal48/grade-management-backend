package com._projects.grade.controller.core;

import java.util.List;
import java.util.stream.Collectors;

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

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("${api.prefix}/grades")
@RequiredArgsConstructor
public class GradeController {
  private final GradeService gradeService;

  @PreAuthorize("hasRole('TEACHER')")
  @PostMapping
  public ResponseEntity<GradeResponseData> createGrade(@RequestBody GradeRequestData gradeRequestData)throws Exception {
    Grade grade = gradeService.createGrade(gradeRequestData);
    return ResponseEntity.ok(GradeMapper.toGradeResponseData(grade));
  }

  @GetMapping("/{id}")
  public ResponseEntity<GradeResponseData> getGradeById(@PathVariable Long id) throws Exception {
    Grade grade = gradeService.getGradeById(id);
    return ResponseEntity.ok(GradeMapper.toGradeResponseData(grade));
  }

  @GetMapping
  public ResponseEntity<List<GradeResponseData>> getAllGrades() throws Exception {
    List<Grade> grades = gradeService.getAllGrades();
    return ResponseEntity.ok(grades.stream().map(GradeMapper::toGradeResponseData).collect(Collectors.toList()));
  }

  @PutMapping("/{id}")
  @PreAuthorize("hasRole('TEACHER')")
  public ResponseEntity<GradeResponseData> updateGrade(@PathVariable Long id, @RequestBody GradeRequestData gradeRequestData) throws Exception {
    Grade grade = gradeService.updateGrade(id, gradeRequestData);
    return ResponseEntity.ok(GradeMapper.toGradeResponseData(grade));
  }

  @DeleteMapping("/{id}")
  @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
  public ResponseEntity<Void> deleteGrade(@PathVariable Long id) throws Exception {
    gradeService.deleteGrade(id);
    return ResponseEntity.noContent().build();
  }

  @GetMapping("/student/{id}")
  public ResponseEntity<List<GradeResponseData>> getGradesByStudentId(@PathVariable Long id) throws Exception {
    List<Grade> grades = gradeService.getGradesByStudentId(id);
    return ResponseEntity.ok(grades.stream().map(GradeMapper::toGradeResponseData).collect(Collectors.toList()));
  }

  @GetMapping("/teacher/{id}")
  public ResponseEntity<List<GradeResponseData>> getGradesByTeacherId(@PathVariable Long id) throws Exception {
    List<Grade> grades = gradeService.getGradesByTeacherId(id);
    return ResponseEntity.ok(grades.stream().map(GradeMapper::toGradeResponseData).collect(Collectors.toList()));
  }
}
