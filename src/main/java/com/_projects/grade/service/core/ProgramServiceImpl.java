package com._projects.grade.service.core;

import com._projects.grade.dto.program.ProgramDTO;
import com._projects.grade.exceptions.ResourceNotFoundException;
import com._projects.grade.model.program.Program;
import com._projects.grade.repository.ProgramRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProgramServiceImpl implements ProgramService {
    private final ProgramRepository programRepository;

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
