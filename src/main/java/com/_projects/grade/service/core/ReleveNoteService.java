package com._projects.grade.service.core;

import com._projects.grade.dto.core.ReleveNoteDTO;

import java.util.List;

public interface ReleveNoteService {
    ReleveNoteDTO genererReleveMock(Long etudiantId, Long semestreId);
    List<ReleveNoteDTO> genererRelevesTousEtudiants();
    List<ReleveNoteDTO> genererRelevesParAnnee(Long etudiantId, String anneeUniversitaire);

}
