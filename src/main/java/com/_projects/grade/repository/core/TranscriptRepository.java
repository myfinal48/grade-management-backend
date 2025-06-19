package com._projects.grade.repository.core;

import com._projects.grade.model.core.Transcript;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TranscriptRepository  extends JpaRepository<Transcript, Long> {
    List<Transcript> findByStudentId(Long id);

    // Nouvelle méthode pour charger les relations
    @Query("SELECT DISTINCT t FROM Transcript t " +
            "LEFT JOIN FETCH t.student " +
            "LEFT JOIN FETCH t.semester s " +
            "LEFT JOIN FETCH s.level l " +
            "LEFT JOIN FETCH l.major " +
            "LEFT JOIN FETCH t.grades g " +
            "LEFT JOIN FETCH g.course " +
            "WHERE t.id = :id")
    Optional<Transcript> findByIdWithDetails(@Param("id") Long id);

    @Query("SELECT DISTINCT t FROM Transcript t " +
            "LEFT JOIN FETCH t.student " +
            "LEFT JOIN FETCH t.semester s " +
            "LEFT JOIN FETCH s.level l " +
            "LEFT JOIN FETCH l.major " +
            "LEFT JOIN FETCH t.grades g " +
            "LEFT JOIN FETCH g.course")
    List<Transcript> findAllWithDetails();
}
