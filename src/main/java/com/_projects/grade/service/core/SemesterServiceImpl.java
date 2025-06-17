package com._projects.grade.service.core;

import java.util.List;

import org.springframework.stereotype.Service;

import com._projects.grade.dto.core.SemesterRequestData;
import com._projects.grade.model.core.Semester;
import com._projects.grade.repository.core.SemesterRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SemesterServiceImpl {
  private final SemesterRepository semesterRepository;

  public List<Semester> getAllSemesters() {
    return semesterRepository.findAll();
  }

  public Semester createSemester(SemesterRequestData data) {
    Semester semester = new Semester();
    semester.setName(data.getName());
    return semesterRepository.save(semester);
  }
}
