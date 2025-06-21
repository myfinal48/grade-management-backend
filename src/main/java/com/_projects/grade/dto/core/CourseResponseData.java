package com._projects.grade.dto.core;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CourseResponseData {
  private String semesterName;
  private String code;
  private String name;
  private String description;
  private Integer credit;
  private Long teacherId;
  private String teacherName;
  private Long id;
}
