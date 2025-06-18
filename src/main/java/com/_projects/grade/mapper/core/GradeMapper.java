package com._projects.grade.mapper.core;

import com._projects.grade.dto.core.GradeResponseData;
import com._projects.grade.model.core.Grade;

public class GradeMapper {
  public static GradeResponseData toGradeResponseData(Grade grade) {
    GradeResponseData gradeResponseData = new GradeResponseData();
    gradeResponseData.setId(grade.getId());
    gradeResponseData.setStudent(UserMapper.toUserResponseData(grade.getStudent()));
    gradeResponseData.setCourse(CourseMapper.toCourseResponseData(grade.getCourse()));
    gradeResponseData.setValue(grade.getValue());
    gradeResponseData.setCreatedAt(grade.getCreatedAt());
    gradeResponseData.setUpdatedAt(grade.getUpdatedAt());
    return gradeResponseData;
  }
}
