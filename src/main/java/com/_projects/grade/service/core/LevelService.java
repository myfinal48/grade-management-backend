package com._projects.grade.service.core;

import com._projects.grade.dto.program.LevelDTO;

public interface LevelService {

    LevelDTO createLevel(Long programId,LevelDTO levelDTO);
}
