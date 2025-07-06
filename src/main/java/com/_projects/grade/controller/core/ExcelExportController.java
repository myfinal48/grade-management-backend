package com._projects.grade.controller.core;

import com._projects.grade.service.core.ExcelExportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("${api.prefix}/export")
@Tag(name = "export-controller", description = "API pour l'exportation des relevés de notes en format Excel")
public class ExcelExportController {

    private final ExcelExportService excelExportUtil;

    @Operation(
            summary = "Exporter des relevés de notes",
            description = "Génère un fichier Excel contenant les relevés de notes filtrés par étudiants, semestres et année universitaire",
            parameters = {
                    @Parameter(
                            name = "studentIds",
                            description = "Liste des IDs étudiants",
                            required = true,
                            array = @ArraySchema(schema = @Schema(type = "integer", example = "1"))
                    ),
                    @Parameter(
                            name = "semesterIds",
                            description = "Liste des IDs semestres",
                            required = true,
                            array = @ArraySchema(schema = @Schema(type = "integer", example = "1"))
                    ),
                    @Parameter(
                            name = "universityYear",
                            description = "Année universitaire (optionnelle)",
                            example = "2023-2024")
            }
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Fichier Excel généré avec succès",
                    content = @Content(mediaType = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                            schema = @Schema(type = "string", format = "binary"))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Requête invalide - paramètres manquants ou incorrects"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erreur interne du serveur"
            )
    })
    @PreAuthorize("hasRole('ADMIN') ?? hasRole('TEACHER')")
    @GetMapping("/transcripts")
    public ResponseEntity<Resource> exportTranscripts(
            @RequestParam("studentIds") List<Long> studentIds,
            @RequestParam("semesterIds") List<Long> semesterIds,
            @RequestParam(value = "universityYear", required = false) String universityYear
    ) {
        try {
            byte[] excelData = excelExportUtil.generateTranscriptsExcel(studentIds, semesterIds, universityYear);
            ByteArrayResource resource = new ByteArrayResource(excelData);

            String fileName = "releves_notes_" + System.currentTimeMillis() + ".xlsx";

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + fileName)
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .contentLength(excelData.length)
                    .body(resource);

        } catch (IOException e) {
            return ResponseEntity.internalServerError()
                    .body(new ByteArrayResource("Erreur lors de la génération du fichier Excel".getBytes()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(new ByteArrayResource(e.getMessage().getBytes()));
        }
    }
}