package com._projects.grade.utils;

import com._projects.grade.dto.program.SemesterDTO;
import com._projects.grade.model.program.Level;
import com._projects.grade.model.program.Semester;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Mapper component for converting between Semester entities and DTOs.
 * This class handles the bidirectional conversion between domain objects and data transfer objects.
 */
@Component
public class SemesterMapper {

    /**
     * Converts a SemesterDTO to a Semester entity.
     *
     * This method creates a new Semester entity from the provided DTO and associates it
     * with the specified Level. If the DTO doesn't have a creation date set,
     * the current date is used as default.
     *
     * @param dto The SemesterDTO containing semester data
     * @param level The Level entity to associate with the semester
     * @return A new Semester entity populated with data from the DTO
     */
    public Semester toEntity(SemesterDTO dto, Level level) {
        LocalDate createdAt = dto.getCreatedAt() != null ? dto.getCreatedAt() : LocalDate.now();

        return Semester.builder()
                .id(dto.getId())
                .name(dto.getName())
                .startDate(dto.getStartDate())
                .endDate(dto.getEndDate())
                .createdAt(createdAt)
                .level(level)
                .build();
    }

    /**
     * Converts a Semester entity to a SemesterDTO.
     *
     * This method creates a new SemesterDTO from the provided entity,
     * including the level ID and name for reference in the client application.
     * Null checks are performed to handle cases where the level association might be missing.
     *
     * @param entity The Semester entity to convert
     * @return A SemesterDTO containing data from the entity
     */
    public SemesterDTO toDto(Semester entity) {
        return SemesterDTO.builder()
                .id(entity.getId())
                .name(entity.getName())
                .startDate(entity.getStartDate())
                .endDate(entity.getEndDate())
                .createdAt(entity.getCreatedAt())
                .levelId(entity.getLevel() != null ? entity.getLevel().getId() : null)
                .levelName(entity.getLevel() != null ? entity.getLevel().getName() : null)
                .build();
    }

    public void updateEntityFromDto(Semester entity, SemesterDTO dto, Level level) {
        entity.setName(dto.getName());
        entity.setStartDate(dto.getStartDate());
        entity.setEndDate(dto.getEndDate());
        entity.setLevel(level);
    }
}
