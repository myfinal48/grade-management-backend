package com._projects.grade.service.core;

import com._projects.grade.dto.program.LevelDTO;
import jakarta.transaction.Transactional;

import java.util.List;

public interface LevelService {

   LevelDTO createLevel(Long programId,LevelDTO levelDTO);



    List<LevelDTO> getAllLevels();

    LevelDTO updateLevel(Long programId, Long levelId, LevelDTO levelDTO);

    LevelDTO getLevelById(Long levelId);

    void deleteLevel(Long levelId);
}
