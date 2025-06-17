package com._projects.grade.repository.core;

import org.springframework.data.jpa.repository.JpaRepository;

import com._projects.grade.model.core.Semester;

public interface SemesterRepository extends JpaRepository<Semester,Long> {
  
}
