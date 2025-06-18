package com._projects.grade.service.core;

import com._projects.grade.dto.core.MajorDTO;
import com._projects.grade.exceptions.APIException;
import com._projects.grade.model.core.Major;
import com._projects.grade.repository.core.MajorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service implementation for managing academic majors.
 * Provides CRUD operations and business logic for Major entities.
 */
@Service
@RequiredArgsConstructor
public class MajorServiceImpl implements MajorService{
    /**
     * Repository for Major entity operations.
     * Injected via constructor using Lombok's @RequiredArgsConstructor.
     */
    private final MajorRepository majorRepository;

    /**
     * Converts a MajorDTO to a Major entity.
     *
     * @param MajorDTO The DTO to convert
     * @return A Major entity populated with data from the DTO
     */
    private Major dtoToEntity(MajorDTO MajorDTO) {
        return Major.builder()
                .id(MajorDTO.getId())
                .name(MajorDTO.getName())
                .description(MajorDTO.getDescription())
                .build();
    }

    /**
     * Converts a Major entity to a MajorDTO.
     *
     * @param Major The entity to convert
     * @return A MajorDTO containing the major's data
     */
    private MajorDTO entityToDto(Major Major) {
        return MajorDTO.builder()
                .id(Major.getId())
                .name(Major.getName())
                .description(Major.getDescription())
                .build();
    }

    /**
     * Creates a new academic major.
     *
     * This method checks if a major with the same name already exists before creating.
     * After successful creation, it returns a list of all majors in the system.
     *
     * @param majorDTO The data transfer object containing major information
     * @return A list of all majors in the system, including the newly created one
     * @throws APIException if a major with the same name already exists
     */
    @Override
    public List<MajorDTO> createMajor(MajorDTO majorDTO) {
        Optional<Major> existingMajor = majorRepository.findByName(majorDTO.getName());

        if (existingMajor.isPresent()) {
            throw new APIException("A major with the name '" + majorDTO.getName() + "' already exists.");
        }

        Major newMajor = dtoToEntity(majorDTO);
        majorRepository.save(newMajor);

        return majorRepository.findAll()
                .stream()
                .map(this::entityToDto)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves all academic majors in the system.
     *
     * @return A list of all majors converted to DTOs
     * @throws APIException if no majors exist in the database
     */
    @Override
    public List<MajorDTO> getAllMajor() {
        List<Major> majors = majorRepository.findAll();

        if (majors.isEmpty()) {
            throw new APIException("No majors found in the system.");
        }

        return majors.stream()
                .map(this::entityToDto)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves a specific academic major by its ID.
     *
     * @param majorId The unique identifier of the major to retrieve
     * @return The major data as a DTO
     * @throws APIException if no major with the given ID exists
     */
    @Override
    public MajorDTO getMajorById(Long majorId) {
        Major major = majorRepository.findById(majorId)
                .orElseThrow(() -> new APIException("Major with ID " + majorId + " not found."));

        return entityToDto(major);
    }

    /**
     * Updates an existing academic major.
     *
     * This method checks if the major exists and ensures that the updated name
     * doesn't conflict with any other existing major.
     *
     * @param majorId The unique identifier of the major to update
     * @param updatedMajor The DTO containing updated major information
     * @return The updated major as a DTO
     * @throws APIException if the major is not found or if the new name conflicts with another major
     */
    @Override
    public MajorDTO updateMajor(Long majorId, MajorDTO updatedMajor) {
        Major existingMajor = majorRepository.findById(majorId)
                .orElseThrow(() -> new APIException("Major with ID " + majorId + " not found."));

        Optional<Major> duplicate = majorRepository.findByName(updatedMajor.getName());
        if (duplicate.isPresent() && !duplicate.get().getId().equals(majorId)) {
            throw new APIException("Another major with the name '" + updatedMajor.getName() + "' already exists.");
        }

        existingMajor.setName(updatedMajor.getName());
        existingMajor.setDescription(updatedMajor.getDescription());

        Major saved = majorRepository.save(existingMajor);
        return entityToDto(saved);
    }

    /**
     * Deletes an academic major by its ID.
     *
     * This method removes a major from the system after verifying it exists.
     *
     * @param majorId The unique identifier of the major to delete
     * @return The deleted major as a DTO before removal
     * @throws APIException if no major with the given ID exists
     */
    @Override
    public MajorDTO deleteMajor(Long majorId) {
        Major existingMajor = majorRepository.findById(majorId)
                .orElseThrow(() -> new APIException("Major with ID " + majorId + " not found."));

        majorRepository.delete(existingMajor);
        return entityToDto(existingMajor);
    }
}
