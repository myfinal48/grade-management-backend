package com._projects.grade.dto.core;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CourseRequestData {
  @NotNull(message = "semesterId is required")
  private Long semesterId;
  private String code;
  private String name;
  private String description;
  private Integer credit;
  private Long teacherId;
}
