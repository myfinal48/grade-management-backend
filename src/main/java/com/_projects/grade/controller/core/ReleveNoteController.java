package com._projects.grade.controller.core;

import com._projects.grade.dto.core.ReleveNoteDTO;
import com._projects.grade.service.core.ReleveNoteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/releves")
public class ReleveNoteController {

    private final ReleveNoteService releveNoteService;

    @Autowired
    public ReleveNoteController(ReleveNoteService releveNoteService) {
        this.releveNoteService = releveNoteService;
    }

    @GetMapping("/{etudiantId}/{semestreId}")
    @PreAuthorize("hasRole('TEACHER')")
    public ResponseEntity<ReleveNoteDTO> getReleve(
            @PathVariable Long etudiantId,
            @PathVariable Long semestreId
    ) {
        ReleveNoteDTO releve = releveNoteService.genererReleveMock(etudiantId, semestreId);
        return ResponseEntity.ok(releve);
    }
}
