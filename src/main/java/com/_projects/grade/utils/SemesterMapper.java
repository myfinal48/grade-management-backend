package com._projects.grade.utils;

import com._projects.grade.dto.core.SemesterDTO;
import com._projects.grade.model.core.Level;
import com._projects.grade.model.core.Semester;
import org.springframework.stereotype.Component;

import java.time.LocalDate;


@Component
public class SemesterMapper {


    public Semester toEntity(SemesterDTO dto, Level level) {
        LocalDate createdAt = dto.getCreatedAt() != null ? dto.getCreatedAt() : LocalDate.now();

        return Semester.builder()
                .id(dto.getId())
                .name(dto.getName())
                .startDate(dto.getStartDate())
                .endDate(dto.getEndDate())
                .createdAt(createdAt)
                .level(level)
                .universityYear(dto.getUniversityYear())
                .build();
    }


    public SemesterDTO toDto(Semester entity) {
        return SemesterDTO.builder()
                .id(entity.getId())
                .name(entity.getName())
                .startDate(entity.getStartDate())
                .endDate(entity.getEndDate())
                .createdAt(entity.getCreatedAt())
                .levelId(entity.getLevel() != null ? entity.getLevel().getId() : null)
                .levelName(entity.getLevel() != null ? entity.getLevel().getName() : null)
                .universityYear(entity.getUniversityYear())
                .build();
    }

    public void updateEntityFromDto(Semester entity, SemesterDTO dto, Level level) {
        entity.setName(dto.getName());
        entity.setStartDate(dto.getStartDate());
        entity.setEndDate(dto.getEndDate());
        entity.setLevel(level);
        entity.setUniversityYear(dto.getUniversityYear());
    }
}
