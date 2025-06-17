package com._projects.grade.service.core;

import java.util.List;

import com._projects.grade.dto.core.CourseRequestData;
import com._projects.grade.model.core.Course;

public interface CourseService {
  List<Course> getAllCourses();

  Course getCourseById(Long id);

  Course createCourse(CourseRequestData data);

  Course updateCourse(Long id, CourseRequestData data);

  void deleteCourse(Long id);
}
