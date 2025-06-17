package com._projects.grade.dto.core;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CourseRequestData {
  private Long semesterId;
  private String code;
  private String name;
  private String description;
  private Integer credit;
}
