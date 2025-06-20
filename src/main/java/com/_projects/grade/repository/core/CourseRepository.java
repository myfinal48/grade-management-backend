package com._projects.grade.repository.core;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com._projects.grade.model.core.Course;

public interface CourseRepository extends JpaRepository<Course, Long> {

  List<Course> findByTeacherId(Long teacherId);

}
