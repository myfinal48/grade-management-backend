package com._projects.grade.service.core;

import com._projects.grade.model.core.UniversityInfo;
import java.util.List;

public interface UniversityInfoService {

    // GET (Single)
    UniversityInfo getUniversityInfo();

    // GET (All)
    List<UniversityInfo> getAllUniversityInfos();

    UniversityInfo getUniversityInfoById(Long id);


    // POST (Create)
    UniversityInfo createUniversityInfo(UniversityInfo info);

    // PUT (Update)
    UniversityInfo updateUniversityInfo(UniversityInfo info);

    // DELETE
    boolean deleteUniversityInfo(Long id);

}