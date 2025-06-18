package com._projects.grade.service.core;

import com._projects.grade.dto.core.LevelDTO;
import com._projects.grade.exceptions.DuplicateEntityException;
import com._projects.grade.exceptions.ResourceNotFoundException;
import com._projects.grade.model.core.Level;
import com._projects.grade.model.core.Major;
import com._projects.grade.repository.core.LevelRepository;
import com._projects.grade.repository.core.MajorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service implementation for managing academic levels.
 * Provides CRUD operations and business logic for Level entities.
 * Each level belongs to a specific major and represents a stage of study (e.g., Year 1, Year 2).
 */
@Service
@RequiredArgsConstructor
public class LevelServiceImpl implements LevelService {

    /**
     * Repository for Level entity operations.
     * Injected via constructor using Lombok's @RequiredArgsConstructor.
     */
    private final LevelRepository levelRepository;

    /**
     * Repository for Major entity operations.
     * Used to verify major existence and establish relationships.
     */
    private final MajorRepository majorRepository;

    /**
     * Converts a LevelDTO to a Level entity.
     * Associates the level with the provided major.
     *
     * @param dto The DTO to convert
     * @param major The Major entity to associate with this level
     * @return A Level entity populated with data from the DTO
     */
    private Level dtoToEntity(LevelDTO dto, Major major) {
        return Level.builder()
                .name(dto.getName())
                .major(major)
                .build();
    }

    /**
     * Converts a Level entity to a LevelDTO.
     * Includes both the level data and associated major information.
     *
     * @param level The entity to convert
     * @return A LevelDTO containing the level's data and major reference
     */
    private LevelDTO entityToDto(Level level) {
        return LevelDTO.builder()
                .id(level.getId())
                .name(level.getName())
                .majorId(level.getMajor().getId())
                .majorName(level.getMajor().getName())
                .build();
    }

    /**
     * Creates a new academic level within a specific major.
     *
     * This method ensures that:
     * 1. The specified major exists
     * 2. No level with the same name exists within the major
     *
     * @param majorId The unique identifier of the major to which the level belongs
     * @param levelDTO The data transfer object containing level information
     * @return The created level as a DTO with generated ID
     * @throws ResourceNotFoundException if the major is not found
     * @throws DuplicateEntityException if a level with the same name already exists in the major
     */
    @Override
    public LevelDTO createLevel(Long majorId, LevelDTO levelDTO) {
        Major major = majorRepository.findById(majorId)
                .orElseThrow(() -> new ResourceNotFoundException("Major", "id", majorId));

        boolean exists = levelRepository.existsByNameAndMajorId(levelDTO.getName(), majorId);
        if (exists) {
            throw new DuplicateEntityException("A level with the same name already exists in this major.");
        }

        Level level = dtoToEntity(levelDTO, major);

        Level saved = levelRepository.save(level);

        return entityToDto(saved);
    }

    /**
     * Retrieves all academic levels in the system.
     *
     * @return A list of all levels converted to DTOs
     * @throws ResourceNotFoundException if no levels exist in the database
     */
    @Override
    public List<LevelDTO> getAllLevels() {
        List<Level> levels = levelRepository.findAll();

        if (levels.isEmpty()) {
            throw new ResourceNotFoundException("No levels found in the system.");
        }

        return levels.stream()
                .map(this::entityToDto)
                .collect(Collectors.toList());
    }

    /**
     * Updates an existing academic level.
     *
     * This method allows updating the level name and potentially changing its major.
     * It performs several validations:
     * 1. Verifies that both the major and level exist
     * 2. If changing the level name, ensures the new name is unique within the major
     *
     * @param majorId The unique identifier of the major
     * @param levelId The unique identifier of the level to update
     * @param levelDTO The DTO containing updated level information
     * @return The updated level as a DTO
     * @throws ResourceNotFoundException if the major or level is not found
     * @throws DuplicateEntityException if the new name conflicts with another level in the same major
     */
    @Override
    public LevelDTO updateLevel(Long majorId, Long levelId, LevelDTO levelDTO) {
        Major major = majorRepository.findById(majorId)
                .orElseThrow(() -> new ResourceNotFoundException("Major", "id", majorId));

        Level existing = levelRepository.findById(levelId)
                .orElseThrow(() -> new ResourceNotFoundException("Level", "id", levelId));

        if (!existing.getName().equals(levelDTO.getName())) {
            boolean duplicate = levelRepository.existsByNameAndMajorId(levelDTO.getName(), majorId);
            if (duplicate) {
                throw new DuplicateEntityException("Another level with this name already exists in this major.");
            }
        }

        existing.setName(levelDTO.getName());
        existing.setMajor(major);
        Level updated = levelRepository.save(existing);

        return entityToDto(updated);
    }

    /**
     * Retrieves a specific academic level by its ID.
     *
     * @param levelId The unique identifier of the level to retrieve
     * @return The level data as a DTO, including associated major information
     * @throws ResourceNotFoundException if no level with the given ID exists
     */
    @Override
    public LevelDTO getLevelById(Long levelId) {
        Level level = levelRepository.findById(levelId)
                .orElseThrow(() -> new ResourceNotFoundException("Level", "id", levelId));

        return entityToDto(level);
    }

    /**
     * Deletes an academic level by its ID.
     *
     * This method removes a level from the system after verifying it exists.
     * Any associated data (like semesters or courses) may also be affected
     * depending on the cascade settings in the entity relationships.
     *
     * @param levelId The unique identifier of the level to delete
     * @return The deleted level as a DTO before removal
     * @throws ResourceNotFoundException if no level with the given ID exists
     */
    @Override
    public LevelDTO deleteLevel(Long levelId) {
        Level level = levelRepository.findById(levelId)
                .orElseThrow(() -> new ResourceNotFoundException("Level", "id", levelId));

        levelRepository.delete(level);

        return entityToDto(level);
    }
}
