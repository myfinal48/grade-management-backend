package com._projects.grade.service.core;

import com._projects.grade.dto.core.LevelDTO;
import com._projects.grade.dto.core.MajorDTO;

import java.util.List;

public interface LevelService {

   LevelDTO createLevel(Long majorId, LevelDTO levelDTO);
   List<LevelDTO> getAllLevels();

    LevelDTO updateLevel(Long majorId, Long levelId, LevelDTO levelDTO);

    LevelDTO getLevelById(Long levelId);

    LevelDTO deleteLevel(Long levelId);
}