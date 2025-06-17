package com._projects.grade.repository.core;

import com._projects.grade.model.program.Semester;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SemesterRepository extends JpaRepository<Semester, Long> {
}
