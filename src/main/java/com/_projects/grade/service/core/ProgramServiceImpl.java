package com._projects.grade.service.core;

import com._projects.grade.dto.program.ProgramDTO;
import com._projects.grade.exceptions.APIException;
import com._projects.grade.exceptions.ResourceNotFoundException;
import com._projects.grade.model.program.Program;
import com._projects.grade.repository.ProgramRepository;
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
                            "Program",
                            "name",
                            programDTO.getName()
                    );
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
