package com._projects.grade.controller.core;

import com._projects.grade.dto.core.ReleveNotePdfDto;
import com._projects.grade.service.core.PdfGeneratorService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/pdf-releve")
public class PdfController {

    private final PdfGeneratorService pdfService;

    // Injection via constructeur
    public PdfController(PdfGeneratorService pdfService) {
        this.pdfService = pdfService;
    }

    @GetMapping("/generate")
    @Operation(summary = "Génère un relevé de notes PDF complet")
    public ResponseEntity<byte[]> generateExamplePdf() {
        ReleveNotePdfDto dto = createSampleDto();

        try {
            // Génération du PDF et conversion en byte[]
            byte[] pdfBytes = pdfService.generateRelevePdf(dto).readAllBytes();

            return ResponseEntity.ok()
                    .header("Content-Disposition", "attachment; filename=releve_notes.pdf")
                    .contentType(org.springframework.http.MediaType.APPLICATION_PDF)
                    .body(pdfBytes);
        } catch (Exception e) {
            // Log de l'erreur (à implémenter avec un vrai logger)
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    private ReleveNotePdfDto createSampleDto() {
        List<ReleveNotePdfDto.NoteDto> notes = List.of(
                new ReleveNotePdfDto.NoteDto("INF301", "Algorithmique avancée", 16, 6),
                new ReleveNotePdfDto.NoteDto("INF302", "Bases de données", 14, 6),
                new ReleveNotePdfDto.NoteDto("INF303", "Développement Web", 18, 6),
                new ReleveNotePdfDto.NoteDto("MATH205", "Maths discrètes", 12, 3),
                new ReleveNotePdfDto.NoteDto("ANG101", "Anglais technique", 15, 3),
                new ReleveNotePdfDto.NoteDto("PROJ401", "Projet intégrateur", 17, 6)
        );

        return new ReleveNotePdfDto(
                "Jean Mahamat",
                "2024CM001",
                "Informatique",
                "L3",
                notes,
                15.4,
                "2024/2025",
                "S5",
                30,
                30,
                150,
                14.2,
                "Excellente performance en programmation. Continue sur cette voie !"
        );
    }
}