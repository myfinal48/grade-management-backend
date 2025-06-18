package com._projects.grade.repository.core;

import com._projects.grade.model.core.Level;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LevelRepository extends JpaRepository<Level, Long>{
    boolean existsByNameAndMajorId(String name, Long majorId);

}
