package com._projects.grade.service.core;

import com._projects.grade.dto.core.TranscriptDTO;

import java.util.List;

public interface TranscriptService {
    List<TranscriptDTO> generateStudentsTranscript();
    List<TranscriptDTO> generateTranscriptionByYear(Long etudiantId, String anneeUniversitaire);

    List<TranscriptDTO> getTranscriptsFlexible(
            List<Long> studentIds,
            List<Long> semesterIds,
            String universityYear
    );

    TranscriptDTO getTranscriptById(Long id);

    List<TranscriptDTO> getAllTranscripts();
}
