package com._projects.grade.service.core;

import com._projects.grade.model.core.UniversityInfo;
import com._projects.grade.repository.core.UniversityInfoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UniversityInfoServiceImpl implements UniversityInfoService {

    private final UniversityInfoRepository universityInfoRepository;
    private final MinioService minioService;
    
    @Value("${minio.bucket-name}")
    private String universityLogosBucket;

    @Override
    public UniversityInfo getUniversityInfo() {
        UniversityInfo university = universityInfoRepository.findFirstByOrderByIdAsc()
                .orElse(null);
        return university != null ? enrichWithPresignedUrl(university) : null;
    }

    @Override
    public List<UniversityInfo> getAllUniversityInfos() {
        List<UniversityInfo> universities = universityInfoRepository.findAll();
        return universities.stream()
                .map(this::enrichWithPresignedUrl)
                .toList();
    }

    @Override
    public UniversityInfo getUniversityInfoById(Long id) {
        UniversityInfo university = universityInfoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Information universitaire introuvable avec l'ID: " + id));
        return enrichWithPresignedUrl(university);
    }
    
    private UniversityInfo enrichWithPresignedUrl(UniversityInfo university) {
        if (university.getLogoUrl() != null && !university.getLogoUrl().isEmpty()) {
            try {
                String objectName = university.getLogoUrl();
                if (objectName.startsWith("http")) {
                    int idx = objectName.indexOf("/logos/");
                    if (idx != -1) {
                        objectName = objectName.substring(idx + 1);
                    } else {
                        return university;
                    }
                }

                String presignedUrl = minioService.generatePresignedDownloadUrl(
                    universityLogosBucket,
                    objectName,
                    Duration.ofMinutes(15)
                );
                university.setFullUrl(presignedUrl);
                university.setUrlExpiresAt(LocalDateTime.now().plusMinutes(15));
            } catch (Exception e) {
                university.setFullUrl(null);
                university.setUrlExpiresAt(null);
            }
        }
        return university;
    }

    @Override
    public com._projects.grade.dto.core.PresignedUrlResponse generateLogoUploadUrl(String originalFilename) {
        String extension = "";
        if (originalFilename != null) {
            int dot = originalFilename.lastIndexOf('.');
            if (dot != -1) {
                extension = originalFilename.substring(dot);
            }
        }
        String objectName = "logos/" + java.util.UUID.randomUUID() + extension;
        String url = minioService.generatePresignedUploadUrl(
            universityLogosBucket,
            objectName,
            Duration.ofMinutes(15)
        );
        return new com._projects.grade.dto.core.PresignedUrlResponse(url, objectName);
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