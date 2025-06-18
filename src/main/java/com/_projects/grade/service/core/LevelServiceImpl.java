package com._projects.grade.service.core;

import com._projects.grade.dto.core.LevelDTO;
import com._projects.grade.exceptions.APIException;
import com._projects.grade.exceptions.DuplicateEntityException;
import com._projects.grade.exceptions.ResourceNotFoundException;
import com._projects.grade.model.core.Level;
import com._projects.grade.model.core.Major;
import com._projects.grade.repository.core.LevelRepository;
import com._projects.grade.repository.core.MajorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class LevelServiceImpl implements LevelService {

    private final LevelRepository levelRepository;

    private final MajorRepository majorRepository;

    private Level dtoToEntity(LevelDTO dto, Major major) {
        return Level.builder()
                .name(dto.getName())
                .major(major)
                .build();
    }

    private LevelDTO entityToDto(Level level) {
        return LevelDTO.builder()
                .id(level.getId())
                .name(level.getName())
                .majorId(level.getMajor().getId())
                .majorName(level.getMajor().getName())
                .build();
    }

    @Override
    public LevelDTO updateLevel(Long id, LevelDTO levelDTO) {
        Long majorId = levelDTO.getMajorId();
        if (majorId == null) {
            throw new APIException("Major ID must be provided in the request body.");
        }

        Major major = majorRepository.findById(majorId)
                .orElseThrow(() -> new ResourceNotFoundException("Major", "id", majorId));

        Level existing = levelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Level", "id", id));

        if (!existing.getName().equals(levelDTO.getName())) {
            boolean duplicate = levelRepository.existsByNameAndMajorId(levelDTO.getName(), majorId);
            if (duplicate) {
                throw new DuplicateEntityException("Another level with this name already exists in this major.");
            }
        }

        existing.setName(levelDTO.getName());
        existing.setMajor(major);

        Level updated = levelRepository.save(existing);
        return entityToDto(updated);
    }

    @Override
    public LevelDTO createLevel(Long majorId, LevelDTO levelDTO) {
        Major major = majorRepository.findById(majorId)
                .orElseThrow(() -> new ResourceNotFoundException("Major", "id", majorId));

        boolean exists = levelRepository.existsByNameAndMajorId(levelDTO.getName(), majorId);
        if (exists) {
            throw new DuplicateEntityException("A level with the same name already exists in this major.");
        }

        Level level = dtoToEntity(levelDTO, major);

        Level saved = levelRepository.save(level);

        return entityToDto(saved);
    }

    @Override
    public List<LevelDTO> getAllLevels() {
        List<Level> levels = levelRepository.findAll();

        if (levels.isEmpty()) {
            throw new ResourceNotFoundException("No levels found in the system.");
        }

        return levels.stream()
                .map(this::entityToDto)
                .collect(Collectors.toList());
    }

    @Override
    public LevelDTO getLevelById(Long levelId) {
        Level level = levelRepository.findById(levelId)
                .orElseThrow(() -> new ResourceNotFoundException("Level", "id", levelId));

        return entityToDto(level);
    }

    @Override
    public LevelDTO deleteLevel(Long levelId) {
        Level level = levelRepository.findById(levelId)
                .orElseThrow(() -> new ResourceNotFoundException("Level", "id", levelId));

        levelRepository.delete(level);

        return entityToDto(level);
    }
}
