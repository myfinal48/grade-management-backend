package com._projects.grade.dto.core;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GradeRequestData {
  private Long studentId;
  private Long courseId;
  @Size(min = 0, max = 20)
  private Double value;
}
