package com._projects.grade.service.core;

import com._projects.grade.dto.program.ProgramDTO;
import com._projects.grade.model.program.Program;

import java.util.List;

public interface ProgramService {
    ProgramDTO createProgram(ProgramDTO programDTO);
    List<ProgramDTO> getAllPrograms();
    ProgramDTO getProgramById(Long programId);
    ProgramDTO updateProgram(Long programId, ProgramDTO updatedProgram);
    ProgramDTO deleteProgram(Long programId);


}
