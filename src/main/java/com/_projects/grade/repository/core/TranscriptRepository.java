package com._projects.grade.repository.core;

import com._projects.grade.model.core.Transcript;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TranscriptRepository extends JpaRepository<Transcript, Long> {
    List<Transcript> findByLevel(String level);
    List<Transcript> findBySemester(String semester);
}
