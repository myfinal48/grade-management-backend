package com._projects.grade.service.core;

import com._projects.grade.dto.core.LevelDTO;

import java.util.List;

public interface LevelService {

    LevelDTO updateLevel(Long id, LevelDTO levelDTO);

    LevelDTO createLevel(Long majorId, LevelDTO levelDTO);

   List<LevelDTO> getAllLevels();


    LevelDTO getLevelById(Long levelId);

    LevelDTO deleteLevel(Long levelId);
}