package com._projects.grade.controller.core;

import com._projects.grade.dto.core.TranscriptDTO;
import com._projects.grade.service.core.TranscriptService;
import com._projects.grade.repository.security.UserRepository;
import com._projects.grade.repository.core.SemesterRepository;
import com._projects.grade.model.security.User;
import com._projects.grade.model.core.Semester;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
@RequestMapping("${api.prefix}/transcription")
public class TranscriptController {

    private final TranscriptService transcriptService;
    private final UserRepository userRepository;
    private final SemesterRepository semesterRepository;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<TranscriptDTO>> getOptimizedTranscripts(
            @RequestParam(required = false) List<Long> studentIds,
            @RequestParam(required = false) List<Long> semesterIds,
            @RequestParam(required = false) String universityYear
    ) throws Exception{
        if (studentIds == null || studentIds.isEmpty()) {
            studentIds = userRepository.findByRole(com._projects.grade.model.security.Role.STUDENT)
                .stream().map(User::getId).collect(Collectors.toList());
        }
        if (semesterIds == null || semesterIds.isEmpty()) {
            semesterIds = semesterRepository.findAll().stream().map(Semester::getId).collect(Collectors.toList());
        }
        return ResponseEntity.ok(
                transcriptService.getTranscriptsFlexible(studentIds, semesterIds, universityYear)
        );
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STUDENT')")
    public ResponseEntity<TranscriptDTO> getTranscriptById(@PathVariable Long id) {
        TranscriptDTO transcriptDTO = transcriptService.getTranscriptById(id);

        if (transcriptDTO == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(transcriptDTO);
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<TranscriptDTO>> getAllTranscripts() {
        List<TranscriptDTO> transcripts = transcriptService.getAllTranscripts();

        if (transcripts.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(transcripts);
    }
}
