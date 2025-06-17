package com._projects.grade.service.core;

import com._projects.grade.dto.program.SemesterDTO;
import com._projects.grade.exceptions.ResourceNotFoundException;
import com._projects.grade.model.program.Level;
import com._projects.grade.model.program.Semester;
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

    /**
     * Creates a new semester associated with a specific academic level.
     *
     * This method performs the following steps:
     * 1. Verifies that the specified level exists
     * 2. Converts the DTO to an entity, associating it with the level
     * 3. Validates that the start date is not before the creation date
     * 4. Saves the semester to the database
     *
     * @param semesterDTO The data transfer object containing semester information
     * @param levelId The unique identifier of the level to which the semester belongs
     * @return The created semester as a DTO with generated ID
     * @throws ResourceNotFoundException if the level with the given ID does not exist
     * @throws IllegalArgumentException if the start date is before the creation date
     */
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

    /**
     * Retrieves all semesters in the system.
     *
     * This method fetches all semesters across all levels and programs,
     * and converts them to DTOs for client-side use.
     *
     * @return A list of all semesters converted to DTOs
     */
    @Override
    public List<SemesterDTO> getAllSemesters() {
        return semesterRepository.findAll()
                .stream()
                .map(semesterMapper::toDto)
                .collect(Collectors.toList());
    }





}