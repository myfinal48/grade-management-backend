package com._projects.grade.service.core;

import com._projects.grade.dto.program.LevelDTO;
import com._projects.grade.exceptions.APIException;
import com._projects.grade.exceptions.ResourceNotFoundException;
import com._projects.grade.model.program.Level;
import com._projects.grade.model.program.Program;
import com._projects.grade.repository.core.LevelRepository;
import com._projects.grade.repository.core.ProgramRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LevelServiceImpl implements LevelService {
    private final LevelRepository levelRepository;
    private final ProgramRepository programRepository;

    /**
     * Converts a Level entity to its corresponding DTO representation.
     * This method extracts only the necessary data for client-side use,
     * including the ID of the associated program rather than the full program object.
     *
     * @param level The Level entity to convert
     * @return A LevelDTO containing the level's data
     */
    private LevelDTO entityToDto(Level level) {
        return LevelDTO.builder()
                .id(level.getId())
                .name(level.getName())
                .programId(level.getProgram().getId())
                .programName(level.getProgram().getName())
                .build();
    }

    /**
     * Converts a LevelDTO to its corresponding entity representation.
     * This method creates a new Level entity with the provided program association
     * and initializes an empty list for semesters.
     *
     * @param levelDTO The LevelDTO to convert
     * @param program The Program entity to associate with this level
     * @return A Level entity populated with data from the DTO
     */
    private Level dtoToEntity(LevelDTO levelDTO, Program program) {
        return Level.builder()
                .id(levelDTO.getId())
                .name(levelDTO.getName())
                .program(program)
                .semesters(new ArrayList<>())
                .build();
    }

    /**
     * Creates a new academic level within a specific program.
     *
     * This method ensures that:
     * 1. The specified program exists
     * 2. No level with the same name exists within the program
     *
     * @param programId The unique identifier of the program to which the level belongs
     * @param levelDTO The data transfer object containing level information
     * @return The created level as a DTO with generated ID
     * @throws ResourceNotFoundException if the program is not found or if a level with the same name already exists
     *
     * The @Transactional annotation ensures that the operation is atomic,
     * rolling back if any part of the transaction fails.
     */
    @Transactional
    @Override
    public LevelDTO createLevel(Long programId, LevelDTO levelDTO) {
        Program program = programRepository.findById(programId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Program", "id", programId));

        levelRepository.findByProgramIdAndName(programId, levelDTO.getName())
                .ifPresent(level -> {
                    throw new ResourceNotFoundException(
                            "Level with the same",
                            levelDTO.getName(),
                            "already exist in this program");
                });

        Level level = Level.builder()
                .name(levelDTO.getName())
                .program(program)
                .semesters(new ArrayList<>())
                .build();

        Level savedLevel = levelRepository.save(level);

        return entityToDto(savedLevel);
    }

    @Override
    @Transactional
    public List<LevelDTO> getAllLevels() {
        List<Level> levels = levelRepository.findAll();
        if(levels.isEmpty()){
            throw new APIException("No level create until now !");
        }
        return levelRepository.findAll().stream()
                .map(this::entityToDto)
                .collect(Collectors.toList());
    }

}
