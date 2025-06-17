package com._projects.grade.service.core;

import com._projects.grade.dto.program.LevelDTO;
import jakarta.validation.Valid;

import java.util.List;

public interface LevelService {

    LevelDTO createLevel(Long programId,LevelDTO levelDTO);

    List<LevelDTO> getAllLevels();

    LevelDTO updateLevel(Long levelId, LevelDTO levelDTO);

    LevelDTO getLevelById(Long levelId);
}
