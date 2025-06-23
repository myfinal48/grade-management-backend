package com._projects.grade.service.core;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com._projects.grade.dto.core.GradeRequestData;
import com._projects.grade.model.core.Course;
import com._projects.grade.model.core.Grade;
import com._projects.grade.model.security.Role;
import com._projects.grade.model.security.User;
import com._projects.grade.repository.core.CourseRepository;
import com._projects.grade.repository.core.GradeRepository;
import com._projects.grade.repository.security.UserRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GradeServiceImpl implements GradeService {
  private final GradeRepository gradeRepository;
  private final UserRepository userRepository;
  private final CourseRepository courseRepository;

  @Override
  public Grade createGrade(GradeRequestData grade) {
    User student = userRepository.findById(grade.getStudentId())
        .orElseThrow(() -> new EntityNotFoundException("Student not found with id: " + grade.getStudentId()));
    if (student.getRole().equals(Role.STUDENT)) {
      if (gradeRepository.existsByStudentIdAndCourseId(grade.getStudentId(), grade.getCourseId())) {
        throw new IllegalArgumentException("A grade already exists for this student and course");
      }
      Course course = courseRepository.findById(grade.getCourseId())
          .orElseThrow(() -> new EntityNotFoundException("Course not found with id: " + grade.getCourseId()));
      Grade newGrade = new Grade();
      newGrade.setStudent(student);
      newGrade.setCourse(course);
      newGrade.setValue(grade.getValue());
      newGrade.setCreatedAt(LocalDateTime.now());
      newGrade.setUpdatedAt(LocalDateTime.now());
      return gradeRepository.save(newGrade);
    } else {
      throw new IllegalArgumentException("The provided user is not a student");
    }
  }

  @Override
  public Grade getGradeById(Long id) {
    return gradeRepository.findById(id)
        .orElseThrow(() -> new EntityNotFoundException("Grade not found with id: " + id));
  }

  @Override
  public List<Grade> getAllGrades() {
    return gradeRepository.findAll();
  }

  @Override
  public Grade updateGrade(Long id,GradeRequestData grade) {
    Grade existingGrade = gradeRepository.findById(id)
        .orElseThrow(() -> new EntityNotFoundException("Grade not found with id: " + id));
    existingGrade.setValue(grade.getValue());
    existingGrade.setCourse(courseRepository.findById(grade.getCourseId())
        .orElseThrow(() -> new EntityNotFoundException("Course not found with id: " + grade.getCourseId())));
    existingGrade.setStudent(userRepository.findById(grade.getStudentId())
        .orElseThrow(() -> new EntityNotFoundException("Student not found with id: " + grade.getStudentId())));
    existingGrade.setUpdatedAt(LocalDateTime.now());
    return gradeRepository.save(existingGrade);
  }

  @Override
  public void deleteGrade(Long id) {
    gradeRepository.deleteById(id);
  }

  @Override
  public List<Grade> getGradesByStudentId(Long studentId) {
    return gradeRepository.findByStudentId(studentId);
  }

  @Override
  public List<Grade> getGradesByTeacherId(Long teacherId) {
    return gradeRepository.findByCourse_TeacherId(teacherId);
  }
}
