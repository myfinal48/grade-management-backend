package com._projects.grade.service.core;

import com._projects.grade.dto.core.MajorDTO;

import java.util.List;

public interface MajorService {
  MajorDTO createMajor(MajorDTO majorDTO); 

  List<MajorDTO> getAllMajor();

  MajorDTO getMajorById(Long majorId);

  MajorDTO updateMajor(Long majorId, MajorDTO updatedMajor);

  void deleteMajor(Long majorId);
}
