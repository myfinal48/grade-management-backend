package com._projects.grade.service.core;

import com._projects.grade.dto.core.ReleveNoteDTO;

public interface ReleveNoteService {
    ReleveNoteDTO genererReleveMock(Long etudiantId, Long semestreId);

}
