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
import com._projects.grade.service.core.EmailService;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GradeServiceImpl implements GradeService {
  private final GradeRepository gradeRepository;
  private final UserRepository userRepository;
  private final CourseRepository courseRepository;
  private final EmailService emailService;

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
      Grade savedGrade = gradeRepository.save(newGrade);

      // Call the refactored notification method
      sendGradeNotificationEmail(student, course, savedGrade, false);

      return savedGrade;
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
    
    User student = userRepository.findById(grade.getStudentId())
            .orElseThrow(() -> new EntityNotFoundException("Student not found with id: " + grade.getStudentId()));
    Course course = courseRepository.findById(grade.getCourseId())
            .orElseThrow(() -> new EntityNotFoundException("Course not found with id: " + grade.getCourseId()));
            
    existingGrade.setValue(grade.getValue());
    existingGrade.setCourse(course);
    existingGrade.setStudent(student);
    existingGrade.setUpdatedAt(LocalDateTime.now());
    Grade updatedGrade = gradeRepository.save(existingGrade);

    // Call the refactored notification method
    sendGradeNotificationEmail(student, course, updatedGrade, true);
    
    return updatedGrade;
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

  /**
   * Private helper method to send an email notification for grade creation or update.
   * @param student The student receiving the notification.
   * @param course The course related to the grade.
   * @param grade The grade object.
   * @param isUpdate True if the notification is for an update, false for a creation.
   */
  private void sendGradeNotificationEmail(User student, Course course, Grade grade, boolean isUpdate) {
      if (student.getEmail() == null) {
          return; // Do not proceed if the student has no email
      }

      String actionText = isUpdate ? "Mise à jour de votre note" : "Nouvelle note enregistrée";
      String subject = actionText + " pour le cours : " + course.getName();

      String body = "Bonjour " + student.getFirstName() + ",\n\n" +
                    (isUpdate ? "Votre note pour le cours '" + course.getName() + "' a été mise à jour.\n" +
                              "Nouvelle note : " + grade.getValue() + "\n\n"
                            : "Une nouvelle note de " + grade.getValue() + " a été enregistrée pour le cours '" + course.getName() + "'.\n\n") +
                    "Vous pouvez consulter vos notes à jour sur la plateforme.\n\n" +
                    "Cordialement,\n" +
                    "Le service de scolarité";

      try {
          emailService.sendEmail(student.getEmail(), subject, body);
      } catch (Exception e) {
          String errorContext = isUpdate ? "update" : "creation";
          System.err.println("Could not send grade " + errorContext + " email to " + student.getEmail() + ": " + e.getMessage());
      }
  }
}
