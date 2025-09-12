package com._projects.grade.service.core;

import com._projects.grade.model.core.UniversityInfo;
import com._projects.grade.dto.core.PresignedUrlResponse;
import java.util.List;

public interface UniversityInfoService {

    UniversityInfo getUniversityInfo();

    List<UniversityInfo> getAllUniversityInfos();

    UniversityInfo getUniversityInfoById(Long id);

    UniversityInfo createUniversityInfo(UniversityInfo info);

    UniversityInfo updateUniversityInfo(UniversityInfo info);

    boolean deleteUniversityInfo(Long id);

    PresignedUrlResponse generateLogoUploadUrl(String originalFilename);

}