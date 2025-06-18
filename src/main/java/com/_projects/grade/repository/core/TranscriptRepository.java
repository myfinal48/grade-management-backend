package com._projects.grade.repository.core;

import com._projects.grade.model.core.Transcript;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TranscriptRepository  extends JpaRepository<Transcript, Long> {
    List<Transcript> findByStudentId(Long id);
}
