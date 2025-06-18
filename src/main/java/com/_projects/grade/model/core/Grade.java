package com._projects.grade.model.core;

import java.time.LocalDateTime;

import com._projects.grade.model.security.User;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Grade {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  @ManyToOne
  @JoinColumn(name = "student_id")
  private User student;
  @ManyToOne
  @JoinColumn(name = "course_id")
  private Course course;
  private Double value;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
}
