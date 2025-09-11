package com._projects.grade.controller.core;

import com._projects.grade.service.core.ExcelExportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;

import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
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

import java.util.List;

/**
 * Controller for exporting grade reports and other data to Excel format.
 * Provides endpoints for generating Excel files with academic records.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("${api.prefix}/export")
@Tag(name = "export-controller", description = "APIs for exporting grade reports and academic data to Excel format")
@SecurityRequirement(name = "bearerAuth")
public class ExcelExportController {

    private final ExcelExportService excelExportService;

    @Operation(
            summary = "Export grade reports to Excel",
            description = "Generates an Excel file containing grade reports filtered by students, semesters, and academic year. " +
                    "Accessible to users with ADMIN or TEACHER role.",
            parameters = {
                    @Parameter(
                            name = "studentIds",
                            description = "List of student IDs to include in the export",
                            required = true,
                            example = "1,2,3"
                    ),
                    @Parameter(
                            name = "semesterIds",
                            description = "List of semester IDs to include in the export",
                            required = true,
                            example = "1,2"
                    ),
                    @Parameter(
                            name = "universityYear",
                            description = "Academic year filter (optional) - format: YYYY-YYYY",
                            example = "2023-2024"
                    )
            }
    )
    @ApiResponse(responseCode = "200", description = "Excel file generated successfully", content = @Content(mediaType = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", schema = @Schema(type = "string", format = "binary")))
    @ApiResponse(responseCode = "400", description = "Invalid request - missing or incorrect parameters")
    @ApiResponse(responseCode = "401", description = "Unauthorized - authentication required")
    @ApiResponse(responseCode = "403", description = "Forbidden - insufficient permissions")
    @ApiResponse(responseCode = "500", description = "Internal server error")
    @GetMapping("/transcripts")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_TEACHER')")
    public ResponseEntity<Resource> exportTranscripts(
            @RequestParam("studentIds") List<Long> studentIds,
            @RequestParam("semesterIds") List<Long> semesterIds,
            @RequestParam(value = "universityYear", required = false) String universityYear
    ) {
        byte[] excelData = excelExportService.generateTranscriptsExcel(studentIds, semesterIds, universityYear);
        ByteArrayResource resource = new ByteArrayResource(excelData);

        String fileName = "releves_notes_" + System.currentTimeMillis() + ".xlsx";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + fileName)
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .contentLength(excelData.length)
                .body(resource);
    }
}