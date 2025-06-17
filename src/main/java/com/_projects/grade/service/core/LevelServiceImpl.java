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

    /**
     * Retrieves all academic levels in the system.
     *
     * This method fetches all levels across all programs and converts them to DTOs.
     * Each DTO includes both the level information and the associated program ID and name.
     *
     * @return A list of all levels converted to DTOs
     * @throws APIException if no levels exist in the database
     *
     * The @Transactional annotation ensures consistent database state during the operation.
     */
    @Override
    @Transactional
    public List<LevelDTO> getAllLevels() {
        List<Level> levels = levelRepository.findAll();
        if(levels.isEmpty()){
            throw new APIException("No level create until now !");
        }
        return levels.stream()
                .map(this::entityToDto)
                .collect(Collectors.toList());
    }

    /**
     * Updates an existing academic level.
     *
     * This method allows updating both the level name and its associated program.
     * If the program ID in the DTO differs from the current program, the level
     * will be reassigned to the new program after verifying the program exists.
     *
     * @param id The unique identifier of the level to update
     * @param levelDTO The DTO containing updated level information
     * @return The updated level as a DTO
     * @throws ResourceNotFoundException if the level is not found or if the new program doesn't exist
     *
     * The @Transactional annotation ensures that the operation is atomic,
     * rolling back if any part of the transaction fails.
     */
    /**
     * Updates an existing academic level.
     *
     * This method allows updating both the level name and its associated program.
     * It performs several validations:
     * 1. Ensures the level ID and program ID are not null
     * 2. Verifies the level exists
     * 3. If changing programs, verifies the new program exists
     * 4. If changing the level name, ensures the new name is unique within the program
     *
     * @param levelId The unique identifier of the level to update
     * @param levelDTO The DTO containing updated level information
     * @return The updated level as a DTO
     * @throws IllegalArgumentException if levelId or programId is null
     * @throws ResourceNotFoundException if the level or program is not found, or if the new name conflicts
     *
     * The @Transactional annotation ensures that the operation is atomic,
     * rolling back if any part of the transaction fails.
     */
    @Override
    @Transactional
    public LevelDTO updateLevel(Long levelId, LevelDTO levelDTO) {
        // Validation des paramètres d'entrée
        if (levelId == null) {
            throw new IllegalArgumentException("Level ID must not be null");
        }

        if (levelDTO.getProgramId() == null) {
            throw new IllegalArgumentException("Program ID must not be null");
        }

        Level existingLevel = levelRepository.findById(levelId)
                .orElseThrow(() -> new ResourceNotFoundException("Level", "id", levelId));

        if (!existingLevel.getProgram().getId().equals(levelDTO.getProgramId())) {
            Program newProgram = programRepository.findById(levelDTO.getProgramId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Program", "id", levelDTO.getProgramId()));
            existingLevel.setProgram(newProgram);
        }

        if (!existingLevel.getName().equals(levelDTO.getName())) {
            validateLevelNameUniqueness(levelDTO.getProgramId(), levelDTO.getName());
        }

        existingLevel.setName(levelDTO.getName());

        return entityToDto(levelRepository.save(existingLevel));
    }

    /**
     * Validates that a level name is unique within a program.
     *
     * This helper method checks if a level with the given name already exists
     * in the specified program, and throws an exception if it does.
     *
     * @param programId The ID of the program to check within
     * @param levelName The level name to validate for uniqueness
     * @throws ResourceNotFoundException if a level with the same name already exists in the program
     */
    private void validateLevelNameUniqueness(Long programId, String levelName) {
        levelRepository.findByProgramIdAndName(programId, levelName)
                .ifPresent(level -> {
                    throw new ResourceNotFoundException(
                            "Level with the same" +
                                    levelName +
                                    " A level with this name already exists in the program");
                });
    }

    /**
     * Retrieves a specific academic level by its ID.
     *
     * This method fetches a single level entity by its unique identifier
     * and converts it to a DTO for client-side use.
     *
     * @param id The unique identifier of the level to retrieve
     * @return The level data as a DTO, including associated program information
     * @throws ResourceNotFoundException if no level with the given ID exists
     *
     * The @Transactional annotation ensures consistent database state during the operation.
     */
    @Override
    @Transactional
    public LevelDTO getLevelById(Long id) {
        Level level = levelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Level", "id", id));
        return entityToDto(level);
    }

    /**
     * Deletes an academic level by its ID.
     * <p>
     * This method removes a level from the system and returns the deleted level's data.
     * If the level has associated semesters, they will also be deleted due to the
     * cascade relationship defined in the entity.
     *
     * @param id The unique identifier of the level to delete
     * @throws ResourceNotFoundException if no level with the given ID exists
     *                                   <p>
     *                                   The @Transactional annotation ensures that the operation is atomic,
     *                                   rolling back if any part of the transaction fails.
     */
    @Override
    @Transactional
    public void deleteLevel(Long levelId) {
        Level level = levelRepository.findById(levelId)
                .orElseThrow(() -> new ResourceNotFoundException("Level", "levelId", levelId));

        LevelDTO deletedLevelDto = entityToDto(level);

        levelRepository.delete(level);
    }



}
