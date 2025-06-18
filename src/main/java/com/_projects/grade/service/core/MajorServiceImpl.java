package com._projects.grade.service.core;

import com._projects.grade.dto.core.MajorDTO;
import com._projects.grade.exceptions.APIException;
import com._projects.grade.exceptions.ResourceNotFoundException;
import com._projects.grade.model.core.Major;
import com._projects.grade.repository.core.MajorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MajorServiceImpl implements MajorService{
    /**
     * Repository for Major entity operations.
     * Injected via constructor using Lombok's @RequiredArgsConstructor.
     */
    private  final MajorRepository majorRepository;

    private Major dtoToEntity(MajorDTO MajorDTO) {
        return Major.builder()
                .id(MajorDTO.getId())
                .name(MajorDTO.getName())
                .description(MajorDTO.getDescription())
                .build();
    }

    private MajorDTO entityToDto(Major Major) {
        return MajorDTO.builder()
                .id(Major.getId())
                .name(Major.getName())
                .description(Major.getDescription())
                .build();
    }


    @Override
    public List<MajorDTO> createMajor(MajorDTO majorDTO) {
        Optional<Major> existingMajor = majorRepository.findByName(majorDTO.getName());

        if (existingMajor.isPresent()) {
            throw new APIException("A major with the name '" + majorDTO.getName() + "' already exists.");
        }

        Major newMajor = dtoToEntity(majorDTO);
        majorRepository.save(newMajor);

        return majorRepository.findAll()
                .stream()
                .map(this::entityToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<MajorDTO> getAllMajor() {
        List<Major> majors = majorRepository.findAll();

        if (majors.isEmpty()) {
            throw new APIException("No majors found in the system.");
        }

        return majors.stream()
                .map(this::entityToDto)
                .collect(Collectors.toList());
    }


    @Override
    public MajorDTO getMajorById(Long majorId) {
        Major major = majorRepository.findById(majorId)
                .orElseThrow(() -> new APIException("Major with ID " + majorId + " not found."));

        return entityToDto(major);
    }


    @Override
    public MajorDTO updateMajor(Long majorId, MajorDTO updatedMajor) {
        Major existingMajor = majorRepository.findById(majorId)
                .orElseThrow(() -> new APIException("Major with ID " + majorId + " not found."));

        Optional<Major> duplicate = majorRepository.findByName(updatedMajor.getName());
        if (duplicate.isPresent() && !duplicate.get().getId().equals(majorId)) {
            throw new APIException("Another major with the name '" + updatedMajor.getName() + "' already exists.");
        }

        existingMajor.setName(updatedMajor.getName());
        existingMajor.setDescription(updatedMajor.getDescription());

        Major saved = majorRepository.save(existingMajor);
        return entityToDto(saved);
    }


    @Override
    public MajorDTO deleteMajor(Long majorId) {
        Major existingMajor = majorRepository.findById(majorId)
                .orElseThrow(() -> new APIException("Major with ID " + majorId + " not found."));

        majorRepository.delete(existingMajor);
        return entityToDto(existingMajor); // ou retourne un message personnalisé
    }

}
