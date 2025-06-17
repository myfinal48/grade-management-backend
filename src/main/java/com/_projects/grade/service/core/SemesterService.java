package com._projects.grade.service.core;

import com._projects.grade.dto.program.SemesterDTO;

import java.util.List;

public interface SemesterService {

    SemesterDTO createSemester(SemesterDTO semesterDTO, Long levelId);

    List<SemesterDTO> getAllSemesters();


    SemesterDTO updateSemester(Long id, SemesterDTO semesterDTO);

    SemesterDTO getSemesterById(Long id);

    void deleteSemester(Long id);

    List<SemesterDTO> getSemestersByLevel(Long levelId);
}
