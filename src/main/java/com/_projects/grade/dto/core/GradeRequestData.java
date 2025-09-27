package com._projects.grade.dto.core;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GradeRequestData {
  private Long studentId;
  private Long courseId;
  @DecimalMin("0")
  @DecimalMax("20")
  private Double value;
}
