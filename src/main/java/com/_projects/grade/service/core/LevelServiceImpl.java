package com._projects.grade.service.core;


import com._projects.grade.dto.program.LevelDTO;
import com._projects.grade.dto.program.ProgramDTO;
import com._projects.grade.dto.program.SemesterDTO;
import com._projects.grade.exceptions.APIException;
import com._projects.grade.exceptions.ResourceNotFoundException;
import com._projects.grade.model.program.Level;
import com._projects.grade.model.program.Program;
import com._projects.grade.model.program.Semester;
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
     * including the ID of the associated Program rather than the full Program object.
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
     * This method creates a new Level entity with the provided Program association
     * and initializes an empty list for semesters.
     *
     * @param levelDTO The LevelDTO to convert
     * @param Program The Program entity to associate with this level
     * @return A Level entity populated with data from the DTO
     */
    private Level dtoToEntity(LevelDTO levelDTO, Program Program) {
        return Level.builder()
                .id(levelDTO.getId())
                .name(levelDTO.getName())
                .program(Program)
                .semesters(new ArrayList<>())
                .build();
    }

    /**
     * Creates a new academic level within a specific Program.
     *
     * This method ensures that:
     * 1. The specified Program exists
     * 2. No level with the same name exists within the Program
     *
     * @param ProgramId The unique identifier of the Program to which the level belongs
     * @param levelDTO The data transfer object containing level information
     * @return The created level as a DTO with generated ID
     * @throws ResourceNotFoundException if the Program is not found or if a level with the same name already exists
     *
     * The @Transactional annotation ensures that the operation is atomic,
     * rolling back if any part of the transaction fails.
     */
    @Transactional
    @Override
    public LevelDTO createLevel(Long ProgramId, LevelDTO levelDTO) {
        Program Program = programRepository.findById(ProgramId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Program", "id", ProgramId));

        levelRepository.findByProgramIdAndName(ProgramId, levelDTO.getName())
                .ifPresent(level -> {
                    throw new ResourceNotFoundException(
                            "Level with the same",
                            levelDTO.getName(),
                            "already exist in this Program");
                });

        Level level = dtoToEntity(levelDTO, Program);
        Level savedLevel = levelRepository.save(level);
        return entityToDto(savedLevel);
    }


    /**
     * Retrieves all academic levels in the system.
     *
     * This method fetches all levels across all Programs and converts them to DTOs.
     * Each DTO includes both the level information and the associated Program ID and name.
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
     * This method allows updating both the level name and its associated Program.
     * If the Program ID in the DTO differs from the current Program, the level
     * will be reassigned to the new Program after verifying the Program exists.
     *
     * @param id The unique identifier of the level to update
     * @param levelDTO The DTO containing updated level information
     * @return The updated level as a DTO
     * @throws ResourceNotFoundException if the level is not found or if the new Program doesn't exist
     *
     * The @Transactional annotation ensures that the operation is atomic,
     * rolling back if any part of the transaction fails.
     */
    /**
     * Updates an existing academic level.
     *
     * This method allows updating both the level name and its associated Program.
     * It performs several validations:
     * 1. Ensures the level ID and Program ID are not null
     * 2. Verifies the level exists
     * 3. If changing Programs, verifies the new Program exists
     * 4. If changing the level name, ensures the new name is unique within the Program
     *
     * @param levelId The unique identifier of the level to update
     * @param levelDTO The DTO containing updated level information
     * @return The updated level as a DTO
     * @throws IllegalArgumentException if levelId or ProgramId is null
     * @throws ResourceNotFoundException if the level or Program is not found, or if the new name conflicts
     *
     * The @Transactional annotation ensures that the operation is atomic,
     * rolling back if any part of the transaction fails.
     */
    @Override
    @Transactional
    public LevelDTO updateLevel(Long programId, Long levelId, LevelDTO levelDTO) {
        if (levelId == null || programId == null) {
            throw new IllegalArgumentException("Level ID and Program ID must not be null");
        }

        // 1. Vérifie si le niveau existe
        Level existingLevel = levelRepository.findById(levelId)
                .orElseThrow(() -> new ResourceNotFoundException("Level", "id", levelId));

        // 2. Vérifie si le nouveau programme existe
        Program newProgram = programRepository.findById(programId)
                .orElseThrow(() -> new ResourceNotFoundException("Program", "id", programId));

        // 3. Si le nom a changé, on vérifie qu'il n'existe pas déjà dans ce programme
        if (!existingLevel.getName().equals(levelDTO.getName()) ||
                !existingLevel.getProgram().getId().equals(programId)) {
            levelRepository.findByProgramIdAndName(programId, levelDTO.getName())
                    .ifPresent(level -> {
                        throw new ResourceNotFoundException(
                                "Level with name '" + levelDTO.getName() + "' already exists in this program");
                    });
        }

        // 4. Mise à jour des données
        existingLevel.setName(levelDTO.getName());
        existingLevel.setProgram(newProgram);

        Level updatedLevel = levelRepository.save(existingLevel);
        return entityToDto(updatedLevel);
    }


    /**
     * Retrieves a specific academic level by its ID.
     *
     * This method fetches a single level entity by its unique identifier
     * and converts it to a DTO for client-side use.
     *
     * @param id The unique identifier of the level to retrieve
     * @return The level data as a DTO, including associated Program information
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
     *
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
