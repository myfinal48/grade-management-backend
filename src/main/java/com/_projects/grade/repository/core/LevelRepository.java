package com._projects.grade.repository.core;

import com._projects.grade.model.program.Level;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface LevelRepository extends JpaRepository<Level, Long> {
    /**
     * Finds all levels associated with a specific program.
     *
     * @param programId The unique identifier of the program
     * @return List of levels belonging to the specified program
     */
    List<Level> findByProgramId(Long programId);

    /**
     * Finds a level by its name within a specific program.
     * This query ensures that level names are unique within each program.
     *
     * @param programId The unique identifier of the program
     * @param name The name of the level to find
     * @return Optional containing the level if found, or empty if not found
     */
    @Query("SELECT l FROM Level l WHERE l.program.id = :programId AND l.name = :name")
    Optional<Level> findByProgramIdAndName(
            @Param("programId") Long programId,
            @Param("name") String name);

    boolean existsByProgramIdAndName(@NotNull(message = "major ID is required") Long programId, @NotBlank(message = "Level name is required") @Size(min = 2, max = 100, message = "Level name must be between 2 and 100 characters") String name);
}