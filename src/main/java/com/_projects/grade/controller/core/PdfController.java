package com._projects.grade.controller.core;

import com._projects.grade.dto.core.TranscriptPdfDto;
import com._projects.grade.service.core.PdfGeneratorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com._projects.grade.repository.security.UserRepository;
import com._projects.grade.repository.core.SemesterRepository;
import com._projects.grade.model.security.Role;
import com._projects.grade.model.security.User;
import com._projects.grade.model.core.Semester;

import java.io.ByteArrayInputStream;
import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("${api.prefix}/pdf-transcript")
public class PdfController {

    private final PdfGeneratorService pdfGeneratorService;
    private final UserRepository userRepository;
    private final SemesterRepository semesterRepository;

    @GetMapping("/generate-multiple")
    public ResponseEntity<byte[]> generateMultipleTranscripts(
            @RequestParam(required = false) List<Long> studentIds,
            @RequestParam(required = false) List<Long> semesterIds,
            @RequestParam(required = false) String universityYear,
            @RequestParam(required = false) Long universityId // <-- Ajout ici
    ) throws Exception{
        try {
            if (studentIds == null || studentIds.isEmpty()) {
                studentIds = userRepository.findByRole(Role.STUDENT)
                        .stream().map(User::getId).toList();
            }
            if (semesterIds == null || semesterIds.isEmpty()) {
                semesterIds = semesterRepository.findAll()
                        .stream().map(Semester::getId).toList();
            }

            List<TranscriptPdfDto> transcripts = pdfGeneratorService.getTranscriptsByIds(studentIds, semesterIds, universityYear);

            ByteArrayInputStream zipStream = pdfGeneratorService.generateTranscriptsBatch(transcripts, universityId); // <-- Passe l'ID ici

            HttpHeaders headers = new HttpHeaders();
            headers.add("Content-Disposition", "attachment; filename=transcripts.zip");

            return ResponseEntity
                    .ok()
                    .headers(headers)
                    .body(zipStream.readAllBytes());

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

}