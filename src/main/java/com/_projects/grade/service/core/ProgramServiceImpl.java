package com._projects.grade.service.core;

import com._projects.grade.dto.program.ProgramDTO;
import com._projects.grade.exceptions.APIException;
import com._projects.grade.exceptions.DuplicateEntityException;
import com._projects.grade.exceptions.ResourceNotFoundException;
import com._projects.grade.model.program.Program;
import com._projects.grade.repository.core.ProgramRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProgramServiceImpl implements ProgramService {
    /**
     * Repository for Program entity operations.
     * Injected via constructor using Lombok's @RequiredArgsConstructor.
     */
    private final ProgramRepository programRepository;

    /**
     * Creates a new academic program.
     *
     * @param programDTO The data transfer object containing program information
     * @return The created program as a DTO with generated ID
     * @throws ResourceNotFoundException if a program with the same name already exists
     */
    @Override
    public ProgramDTO createProgram(ProgramDTO programDTO) {
        // Vérifier si un programme avec le même nom existe déjà
        programRepository.findByName(programDTO.getName())
                .ifPresent(program -> {
                    throw new ResourceNotFoundException(
                            "Program with name" + programDTO.getName() + "already exist!");
                });

        Program program = dtoToEntity(programDTO);
        Program savedProgram = programRepository.save(program);
        return entityToDto(savedProgram);
    }

    /**
     * Retrieves all academic programs in the system.
     *
     * @return A list of all programs converted to DTOs
     * @throws APIException if no programs exist in the database
     */
    @Override
    public List<ProgramDTO> getAllPrograms() {
        List<Program> programs = programRepository.findAll(); // 1. Récupérer tous les programmes

        if (programs.isEmpty()) {
            throw new APIException("No program created until now !");
        }

        return programs.stream()
                .map(this::entityToDto)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves a specific academic program by its ID.
     *
     * @param programId The unique identifier of the program to retrieve
     * @return The program data as a DTO
     * @throws ResourceNotFoundException if no program with the given ID exists
     */
    @Override
    public ProgramDTO getProgramById(Long programId) {
        Program program = programRepository.findById(programId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Program", "id", programId));

        return entityToDto(program);
    }

    /**
     * Updates an existing academic program.
     *
     * @param programId The unique identifier of the program to update
     * @param updatedProgram The DTO containing updated program information
     * @return The updated program as a DTO
     * @throws ResourceNotFoundException if no program with the given ID exists
     */
    @Override
    @Transactional
    public ProgramDTO updateProgram(Long programId, ProgramDTO programDTO) {
        Program existingProgram = programRepository.findById(programId)
                .orElseThrow(() -> new ResourceNotFoundException("Program", "id", programId));

        if (!existingProgram.getName().equals(programDTO.getName())) {
            checkProgramNameAvailability(programDTO.getName());
        }

        existingProgram.setName(programDTO.getName());
        existingProgram.setDescription(programDTO.getDescription());

        return entityToDto(existingProgram);
    }


    private void checkProgramNameAvailability(String name) {
        if (programRepository.existsByName(name)) {
            throw new DuplicateEntityException("Program with name " + name + " already exist");
        }
    }

    /**
     * Deletes an academic program by its ID.
     *
     * @param programId The unique identifier of the program to delete
     * @return The deleted program as a DTO before removal
     * @throws ResourceNotFoundException if no program with the given ID exists
     *
     * The @Transactional annotation ensures that the operation is atomic,
     * rolling back if any part of the transaction fails.
     */
    @Override
    @Transactional
    public ProgramDTO deleteProgram(Long programId) {
        Program programToDelete = programRepository.findById(programId)
                .orElseThrow(() -> new ResourceNotFoundException("Program with", "id", programId));

        ProgramDTO deletedProgramDto = entityToDto(programToDelete);

        programRepository.delete(programToDelete);

        return deletedProgramDto;
    }

    private Program dtoToEntity(ProgramDTO programDTO) {
        return Program.builder()
                .id(programDTO.getId())
                .name(programDTO.getName())
                .description(programDTO.getDescription())
                .build();
    }

    private ProgramDTO entityToDto(Program program) {
        return ProgramDTO.builder()
                .id(program.getId())
                .name(program.getName())
                .description(program.getDescription())
                .build();
    }


}
