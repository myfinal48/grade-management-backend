package com._projects.grade.service.core;

import java.util.List;

import org.springframework.stereotype.Service;

import com._projects.grade.repository.core.CourseRepository;
import com._projects.grade.repository.core.SemesterRepository;
import com._projects.grade.dto.core.CourseRequestData;
import com._projects.grade.model.core.Course;
import com._projects.grade.model.core.Semester;
import jakarta.persistence.EntityNotFoundException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CourseServiceImpl implements CourseService {
  private final CourseRepository courseRepository;
  private final SemesterRepository semesterRepository;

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

    return courseRepository.save(course);
  }
  @Override
  public Course updateCourse(Long id, CourseRequestData data) {
    Course course = getCourseById(id);
    course.setCode(data.getCode());
    course.setName(data.getName());
    course.setDescription(data.getDescription());
    course.setCredit(data.getCredit());
    return courseRepository.save(course);
  }

  @Override
  public void deleteCourse(Long id) {
    Course course = getCourseById(id);
    courseRepository.delete(course);
  }
}
