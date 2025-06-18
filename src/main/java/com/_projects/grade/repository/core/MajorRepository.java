package com._projects.grade.repository.core;

import com._projects.grade.model.core.Major;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MajorRepository extends JpaRepository<Major, Long> {
    Optional<Major> findByName(String name);

    boolean existsByName(String name);
}
