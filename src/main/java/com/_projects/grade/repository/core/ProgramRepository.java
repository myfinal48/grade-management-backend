package com._projects.grade.repository.core;

import com._projects.grade.model.program.Program;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProgramRepository extends JpaRepository<Program, Long> {
    Optional<Program> findByName( String name);

    boolean existsByName(String name);
}
