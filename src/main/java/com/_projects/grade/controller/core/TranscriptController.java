package com._projects.grade.controller.core;

import com._projects.grade.dto.core.TranscriptDTO;
import com._projects.grade.service.core.TranscriptService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("${api.prefix}/transcription")
public class TranscriptController {

    private final TranscriptService transcriptService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<TranscriptDTO>> getOptimizedTranscripts(
            @RequestParam(required = false) List<Long> studentIds,
            @RequestParam(required = false) List<Long> semesterIds,
            @RequestParam(required = false) String universityYear
    ) {
        return ResponseEntity.ok(
                transcriptService.getTranscriptsFlexible(studentIds, semesterIds, universityYear)
        );
    }
}
