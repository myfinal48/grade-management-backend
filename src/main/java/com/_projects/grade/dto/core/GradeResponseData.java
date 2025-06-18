package com._projects.grade.dto.core;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GradeResponseData {
  private Long id;
  private UserResponseData student;
  private CourseResponseData course;
  private Double value;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
}
