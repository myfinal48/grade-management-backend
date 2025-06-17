package com._projects.grade.controller.core;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com._projects.grade.dto.core.SemesterRequestData;
import com._projects.grade.model.core.Semester;
import com._projects.grade.service.core.SemesterServiceImpl;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("${api.prefix}/semesters")
@RequiredArgsConstructor
public class SemesterController {
  private final SemesterServiceImpl semesterService;

  @GetMapping
  public ResponseEntity<List<Semester>> getAllSemesters() {
    List<Semester> semesters = semesterService.getAllSemesters();
    return ResponseEntity.ok(semesters);
  }

  @PostMapping
  public ResponseEntity<Semester> createSemester(@RequestBody SemesterRequestData data) {
    Semester semester = semesterService.createSemester(data);
    return ResponseEntity.ok(semester);
  }
}
