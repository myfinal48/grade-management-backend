package com._projects.grade.service.core;

import java.util.List;

import org.springframework.stereotype.Service;

import com._projects.grade.repository.core.CourseRepository;
import com._projects.grade.repository.core.SemesterRepository;
import com._projects.grade.repository.security.UserRepository;
import com._projects.grade.dto.core.CourseRequestData;
import com._projects.grade.model.core.Course;
import com._projects.grade.model.core.Semester;
import com._projects.grade.model.security.Role;
import com._projects.grade.model.security.User;

import jakarta.persistence.EntityNotFoundException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CourseServiceImpl implements CourseService {
  private final CourseRepository courseRepository;
  private final SemesterRepository semesterRepository;
  private final UserRepository userRepository;
  @Override
  public List<Course> getAllCourses() {
    return courseRepository.findAll();
  }

  @Override
  public Course getCourseById(Long id) {
    return courseRepository.findById(id).orElseThrow(() -> new RuntimeException("Course not found"));
  }

  @Override
  public Course createCourse(CourseRequestData data) {
    Semester semester = semesterRepository.findById(data.getSemesterId())
        .orElseThrow(() -> new EntityNotFoundException("Semester not found with id: " + data.getSemesterId()));

    Course course = new Course();
    course.setSemester(semester);
    course.setCode(data.getCode());
    course.setName(data.getName());
    course.setDescription(data.getDescription());
    course.setCredit(data.getCredit());

    if (data.getTeacherId() != null) {
      User teacher = userRepository.findById(data.getTeacherId())
          .orElseThrow(() -> new EntityNotFoundException("Teacher not found with id: " + data.getTeacherId()));
      if (teacher.getRole() != Role.TEACHER) {
        throw new IllegalArgumentException("User is not a teacher");
      }
      course.setTeacher(teacher);
    }

    return courseRepository.save(course);
  }
  @Override
  public Course updateCourse(Long id, CourseRequestData data) {
    Course course = getCourseById(id);
    
    Semester semester = semesterRepository.findById(data.getSemesterId())
        .orElseThrow(() -> new EntityNotFoundException("Semester not found with id: " + data.getSemesterId()));
    course.setSemester(semester);
    
    course.setCode(data.getCode());
    course.setName(data.getName());
    course.setDescription(data.getDescription());
    course.setCredit(data.getCredit());
    
    if (data.getTeacherId() != null) {
      User teacher = userRepository.findById(data.getTeacherId())
          .orElseThrow(() -> new EntityNotFoundException("Teacher not found with id: " + data.getTeacherId()));
      if (teacher.getRole() != Role.TEACHER) {
        throw new IllegalArgumentException("User is not a teacher");
      }
      course.setTeacher(teacher);
    } else {
      course.setTeacher(null);
    }
    
    return courseRepository.save(course);
  }

  @Override
  public Course assignTeacherToCourse(Long courseId, Long teacherId) {
    Course course = getCourseById(courseId);
    User teacher = userRepository.findById(teacherId)
        .orElseThrow(() -> new EntityNotFoundException("Teacher not found with id: " + teacherId));
    if(teacher.getRole() != Role.TEACHER) {
      throw new IllegalArgumentException("Teacher is not a teacher");
    }else{
      course.setTeacher(teacher);
      return courseRepository.save(course);
    }
  }

  @Override
  public List<Course> getCoursesByTeacherId(Long teacherId) {
    return courseRepository.findByTeacherId(teacherId);
  }

  @Override
  public void deleteCourse(Long id) {
    Course course = getCourseById(id);
    courseRepository.delete(course);
  }
}
