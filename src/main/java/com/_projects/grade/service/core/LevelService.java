package com._projects.grade.service.core;

import com._projects.grade.dto.program.LevelDTO;

import java.util.List;

public interface LevelService {

    LevelDTO createLevel(Long programId,LevelDTO levelDTO);

    List<LevelDTO> getAllLevels();
}
