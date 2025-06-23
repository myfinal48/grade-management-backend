package com._projects.grade.repository.core;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com._projects.grade.model.core.Grade;

public interface GradeRepository extends JpaRepository<Grade,Long> {

  List<Grade> findByStudentId(Long studentId);
  
  boolean existsByStudentIdAndCourseId(Long studentId, Long courseId);
  
  List<Grade> findByStudentIdAndCourse_SemesterId(Long studentId, Long semesterId);
  
  List<Grade> findByCourse_TeacherId(Long teacherId);
  
}
