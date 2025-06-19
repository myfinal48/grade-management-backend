package com._projects.grade.controller;

import com._projects.grade.util.excelExport.ExcelExportUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/export")
@Tag(name = "Excel Export", description = "API pour l'exportation des données en format Excel")
public class ExcelExportController {

    private final ExcelExportUtil excelExportUtil;

    @Operation(
            summary = "Exporter un relevé de notes",
            description = "Génère un fichier Excel contenant le relevé de notes d'un étudiant pour un semestre donné",
            parameters = {
                    @Parameter(
                            name = "transcriptId",
                            description = "ID du relevé de notes à exporter",
                            required = true,
                            example = "123"
                    )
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
                    description = "Requête invalide"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Relevé de notes non trouvé"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erreur interne du serveur"
            )
    })
    @GetMapping("/releve-notes/{transcriptId}")
    public ResponseEntity<Resource> exportReleveNotes(
            @PathVariable Long transcriptId
    ) throws IOException {
        byte[] excelData = excelExportUtil.generateExcelTranscript(transcriptId);
        ByteArrayResource resource = new ByteArrayResource(excelData);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=releve_notes_" + transcriptId + ".xlsx")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .contentLength(excelData.length)
                .body(resource);
    }
}