package com._projects.grade.controller.core;

import com._projects.grade.dto.core.TranscriptPdfDto;
import com._projects.grade.service.core.PdfGeneratorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayInputStream;
import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/pdf-transcript")
public class PdfController {

    private final PdfGeneratorService pdfGeneratorService;

    @GetMapping("/generate-multiple")
    public ResponseEntity<byte[]> generateMultipleTranscripts(
            @RequestParam(required = false) String level
    ) {
        try {
            List<TranscriptPdfDto> transcripts;

            if (level != null) {
                transcripts = pdfGeneratorService.getTranscriptsByLevel(level);
            } else {
                transcripts = pdfGeneratorService.getTranscriptsByLevel("all");
            }

            ByteArrayInputStream zipStream = pdfGeneratorService.generateTranscriptsBatch(transcripts);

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
