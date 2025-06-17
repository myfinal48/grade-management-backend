package com._projects.grade.controller.core;

import com._projects.grade.service.core.PdfGeneratorService;
import com.itextpdf.text.DocumentException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayInputStream;

@RestController
@RequestMapping("/api/v1/pdf-transcript")
public class PdfController {

    private final PdfGeneratorService pdfGeneratorService;

    public PdfController(PdfGeneratorService pdfGeneratorService) {
        this.pdfGeneratorService = pdfGeneratorService;
    }

    @GetMapping("/generate-multiple")
    public ResponseEntity<byte[]> generateMultipleTranscripts() {
        try {
            ByteArrayInputStream zipStream = pdfGeneratorService.generateTranscriptsBatch(
                    pdfGeneratorService.getAllTranscripts()
            );

            byte[] zipBytes = zipStream.readAllBytes();

            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=transcripts.zip");

            return ResponseEntity.ok()
                    .headers(headers)
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(zipBytes);

        } catch (DocumentException | RuntimeException e) {
            return ResponseEntity.internalServerError()
                    .body(("Erreur lors de la génération des relevés : " + e.getMessage()).getBytes());
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(("Erreur inconnue : " + e.getMessage()).getBytes());
        }
    }
}
