package com._projects.grade.model.core;

import com._projects.grade.model.security.User;
import com.fasterxml.jackson.annotation.JsonIgnore;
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

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Course {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  @ManyToOne
  @JsonIgnore
  @JoinColumn(name = "semester_id")
  private Semester semester;
  @ManyToOne
  @JsonIgnore
  @JoinColumn(name = "teacher_id", nullable = true)
  private User teacher;
  private String code;
  private String name;
  private String description;
  private Integer credit;
}
