package com._projects.grade.service.core;


import com._projects.grade.dto.core.SemesterDTO;
import com._projects.grade.exceptions.ResourceNotFoundException;
import com._projects.grade.model.core.Level;
import com._projects.grade.model.core.Semester;
import com._projects.grade.repository.core.LevelRepository;
import com._projects.grade.repository.core.SemesterRepository;
import com._projects.grade.utils.SemesterMapper;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class SemesterServiceImpl implements SemesterService {

    private final SemesterRepository semesterRepository;
    private final LevelRepository levelRepository;
    private final SemesterMapper semesterMapper;


    @Override
    public SemesterDTO createSemester(SemesterDTO semesterDTO, Long levelId) {
        Level level = levelRepository.findById(levelId)
                .orElseThrow(() -> new ResourceNotFoundException("Level not found with id: " + levelId));

        Semester semester = semesterMapper.toEntity(semesterDTO, level);

        if (semester.getStartDate().isBefore(semester.getCreatedAt())) {
            throw new IllegalArgumentException("The start date cannot be earlier than the creation date");
        }

        Semester savedSemester = semesterRepository.save(semester);

        return semesterMapper.toDto(savedSemester);
    }

    @Override
    public List<SemesterDTO> getAllSemesters() {
        return semesterRepository.findAll()
                .stream()
                .map(semesterMapper::toDto)
                .collect(Collectors.toList());
    }


    @Override
    public SemesterDTO updateSemester(Long id, SemesterDTO semesterDTO) {
        Semester existingSemester = semesterRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Semester not found with id: " + id));

        Level level = null;
        if (semesterDTO.getLevelId() != null) {
            level = levelRepository.findById(semesterDTO.getLevelId())
                    .orElseThrow(() -> new ResourceNotFoundException("Level not found with id: " + semesterDTO.getLevelId()));
        } else {
            level = existingSemester.getLevel();
        }

        semesterMapper.updateEntityFromDto(existingSemester, semesterDTO, level);
        Semester updatedSemester = semesterRepository.save(existingSemester);

        return semesterMapper.toDto(updatedSemester);
    }



    @Override
    public SemesterDTO getSemesterById(Long id) {
        return semesterRepository.findById(id)
                .map(semesterMapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Semester not found with id: " + id));
    }


    @Override
    public void deleteSemester(Long id) {
        Semester semester = semesterRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Level not found with id " + id + " not found"));
        semesterRepository.delete(semester);
    }

    @Override
    public List<SemesterDTO> getSemestersByLevel(Long levelId) {
        Level level = levelRepository.findById(levelId)
                .orElseThrow(() -> new ResourceNotFoundException("Level not found with id " + levelId + " not found"));

        return semesterRepository.findByLevel(level)
                .stream()
                .map(semesterMapper::toDto)
                .collect(Collectors.toList());
    }



}