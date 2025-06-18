package com._projects.grade.repository.core;

import com._projects.grade.model.core.Level;
import com._projects.grade.model.core.Semester;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SemesterRepository extends JpaRepository<Semester, Long> {
    List<Semester> findByLevel(Level level);
    List<Semester> findByUniversityYear(String universityYear);
}

