package com._projects.grade.service.core;

import com._projects.grade.model.core.UniversityInfo;
import com._projects.grade.repository.core.UniversityInfoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UniversityInfoServiceImpl implements UniversityInfoService {

    private final UniversityInfoRepository universityInfoRepository;

    @Override
    public UniversityInfo getUniversityInfo() {
        return universityInfoRepository.findFirstByOrderByIdAsc()
                .orElse(null);
    }

    @Override
    public List<UniversityInfo> getAllUniversityInfos() {
        return universityInfoRepository.findAll();
    }

    @Override
    public UniversityInfo getUniversityInfoById(Long id) {
        return universityInfoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Information universitaire introuvable avec l'ID: " + id));
    }

    @Override
    @Transactional
    public UniversityInfo createUniversityInfo(UniversityInfo info) {
        if (info.getId() != null) {
            throw new IllegalArgumentException("L'ID ne doit pas être fourni pour une création");
        }

        if (info.getName() == null || info.getName().isEmpty()) {
            throw new IllegalArgumentException("Le nom de l'université est requis");
        }

        return universityInfoRepository.save(info);
    }

    @Override
    @Transactional
    public UniversityInfo updateUniversityInfo(UniversityInfo info) {
        if (info.getId() == null) {
            throw new IllegalArgumentException("L'ID est requis pour la mise à jour");
        }

        return universityInfoRepository.findById(info.getId())
                .map(existing -> {
                    if (info.getName() != null) existing.setName(info.getName());
                    if (info.getAddress() != null) existing.setAddress(info.getAddress());
                    if (info.getPhone() != null) existing.setPhone(info.getPhone());
                    if (info.getWebsite() != null) existing.setWebsite(info.getWebsite());
                    if (info.getLogoUrl() != null) existing.setLogoUrl(info.getLogoUrl());

                    return universityInfoRepository.save(existing);
                })
                .orElseThrow(() -> new IllegalArgumentException("Information universitaire introuvable avec l'ID: " + info.getId()));
    }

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