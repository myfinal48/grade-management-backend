package com._projects.grade.mapper.core;

import com._projects.grade.dto.core.CourseResponseData;
import com._projects.grade.model.core.Course;

public class CourseMapper {
  public static CourseResponseData toCourseResponseData(Course course) {
    CourseResponseData courseResponseData = new CourseResponseData();
    courseResponseData.setSemesterName(course.getSemester().getName());
    courseResponseData.setCode(course.getCode());
    courseResponseData.setName(course.getName());
    courseResponseData.setDescription(course.getDescription());
    courseResponseData.setCredit(course.getCredit());
    courseResponseData.setId(course.getId());
    if (course.getTeacher() != null) {
      courseResponseData.setTeacherId(course.getTeacher().getId());
      courseResponseData.setTeacherName(course.getTeacher().getFirstName() + " " + course.getTeacher().getLastName());
    }
    return courseResponseData;
  }
}
