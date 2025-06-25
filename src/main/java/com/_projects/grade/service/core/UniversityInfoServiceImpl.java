package com._projects.grade.service.core;

import com._projects.grade.model.core.UniversityInfo;
import com._projects.grade.repository.core.UniversityInfoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UniversityInfoServiceImpl implements UniversityInfoService {

    private final UniversityInfoRepository universityInfoRepository;

    // GET (Single)
    @Override
    public UniversityInfo getUniversityInfo() {
        return universityInfoRepository.findFirstByOrderByIdAsc()
                .orElse(null);
    }

    // GET (All)
    @Override
    public List<UniversityInfo> getAllUniversityInfos() {
        return universityInfoRepository.findAll();
    }

    // Dans UniversityInfoService.java

    // Dans UniversityInfoServiceImpl.java
    @Override
    public UniversityInfo getUniversityInfoById(Long id) {
        return universityInfoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Information universitaire introuvable avec l'ID: " + id));
    }

    // POST (Create)
    @Override
    @Transactional
    public UniversityInfo createUniversityInfo(UniversityInfo info) {
        // Validation
        if (info.getId() != null) {
            throw new IllegalArgumentException("L'ID ne doit pas être fourni pour une création");
        }

        if (info.getName() == null || info.getName().isEmpty()) {
            throw new IllegalArgumentException("Le nom de l'université est requis");
        }

        return universityInfoRepository.save(info);
    }

    // PUT (Update)
    @Override
    @Transactional
    public UniversityInfo updateUniversityInfo(UniversityInfo info) {
        // Validation
        if (info.getId() == null) {
            throw new IllegalArgumentException("L'ID est requis pour la mise à jour");
        }

        return universityInfoRepository.findById(info.getId())
                .map(existing -> {
                    // Mettre à jour uniquement les champs fournis
                    if (info.getName() != null) existing.setName(info.getName());
                    if (info.getAddress() != null) existing.setAddress(info.getAddress());
                    if (info.getPhone() != null) existing.setPhone(info.getPhone());
                    if (info.getWebsite() != null) existing.setWebsite(info.getWebsite());
                    if (info.getLogoUrl() != null) existing.setLogoUrl(info.getLogoUrl());

                    return universityInfoRepository.save(existing);
                })
                .orElseThrow(() -> new IllegalArgumentException("Information universitaire introuvable avec l'ID: " + info.getId()));
    }

    // DELETE
    @Override
    @Transactional
    public boolean deleteUniversityInfo(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("L'ID ne peut pas être null");
        }

        if (universityInfoRepository.existsById(id)) {
            universityInfoRepository.deleteById(id);
            return true;
        }
        return false;
    }
}