package com._projects.grade.service.core;



import com._projects.grade.dto.core.MajorDTO;

import java.util.List;

public interface MajorService {
    List<MajorDTO> createMajor(MajorDTO majorDTO); // <-- modification ici
    List<MajorDTO> getAllMajor();
    MajorDTO getMajorById(Long majorId);
    MajorDTO updateMajor(Long majorId, MajorDTO updatedMajor);
    MajorDTO deleteMajor(Long majorId);
}

