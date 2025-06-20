package com._projects.grade.repository.core;

import com._projects.grade.model.core.Transcript;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TranscriptRepository  extends JpaRepository<Transcript, Long> {
    List<Transcript> findByStudentId(Long id);
}
