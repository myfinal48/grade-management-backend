package com._projects.grade.service.core;

import java.util.List;

import com._projects.grade.dto.core.GradeRequestData;
import com._projects.grade.model.core.Grade;

public interface GradeService {
  Grade createGrade(GradeRequestData grade);

  Grade getGradeById(Long id);

  List<Grade> getAllGrades();

  Grade updateGrade(Long id, GradeRequestData grade);

  List<Grade> getGradesByStudentId(Long studentId);

  void deleteGrade(Long id);

  List<Grade> getGradesByTeacherId(Long teacherId);
}
