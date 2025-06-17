package com._projects.grade.controller.core;

import com._projects.grade.dto.core.TranscriptPdfDto;
import com._projects.grade.dto.core.GradeDto;
import com._projects.grade.service.core.PdfGeneratorService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@RestController
@RequestMapping("/api/v1/pdf-transcript")
public class PdfController {

    private final PdfGeneratorService pdfService;

    public PdfController(PdfGeneratorService pdfService) {
        this.pdfService = pdfService;
    }

    @GetMapping("/generate-multiple")
    @Operation(summary = "Generate multiple PDF transcripts and return them as a ZIP file")
    public ResponseEntity<byte[]> generateMultiplePdfAsZip() {
        try {
            // Simuler des données fictives
            List<TranscriptPdfDto> pdfDataList = List.of(
                    createSampleDto("Jean Mahamat", "2024CM001"),
                    createSampleDto("Fatima Djamal", "2024CM002"),
                    createSampleDto("Hassan Ibrahim", "2024CM003")
            );

            ByteArrayOutputStream zipBaos = new ByteArrayOutputStream();
            ZipOutputStream zipOut = new ZipOutputStream(zipBaos);

            for (TranscriptPdfDto dto : pdfDataList) {
                try (InputStream pdfStream = pdfService.generateTranscriptPdf(dto)) {
                    ZipEntry zipEntry = new ZipEntry(dto.getStudentId() + "_transcript.pdf");
                    zipOut.putNextEntry(zipEntry);

                    byte[] buffer = pdfStream.readAllBytes();
                    zipOut.write(buffer);
                    zipOut.closeEntry();
                }
            }

            zipOut.close(); // Termine le zip
            byte[] zipBytes = zipBaos.toByteArray();

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=transcripts.zip")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(zipBytes);

        } catch (Exception e) {
            e.printStackTrace(); // à remplacer par logger.error(...)
            return ResponseEntity.internalServerError().build();
        }
    }

    private TranscriptPdfDto createSampleDto(String studentName, String studentId) {
        List<GradeDto> grades = List.of(
                new GradeDto("INF301", "Advanced Algorithms", 16, 6),
                new GradeDto("INF302", "Database Systems", 14, 6),
                new GradeDto("INF303", "Web Development", 18, 6),
                new GradeDto("MATH205", "Discrete Mathematics", 12, 3),
                new GradeDto("ENG101", "Technical English", 15, 3),
                new GradeDto("PROJ401", "Capstone Project", 17, 6)
        );

        return new TranscriptPdfDto(
                studentName,
                studentId,
                "Computer Science",
                "L3",
                grades,
                15.4,
                "2024/2025",
                "S5",
                30,
                30,
                150,
                14.2,
                "Excellent performance in programming. Keep up the good work!"
        );
    }
}
