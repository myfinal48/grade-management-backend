package com._projects.grade.controller.core;

import com._projects.grade.dto.core.TranscriptPdfDto;
import com._projects.grade.model.core.Semester;
import com._projects.grade.model.security.Role;
import com._projects.grade.model.security.User;
import com._projects.grade.repository.core.SemesterRepository;
import com._projects.grade.repository.security.UserRepository;
import com._projects.grade.service.core.PdfGeneratorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.ByteArrayInputStream;
import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("${api.prefix}/pdf-transcript")
@Tag(name = "pdf-controller", description = "APIs for generating PDF transcripts")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
public class PdfController {

        private final PdfGeneratorService pdfGeneratorService;
        private final UserRepository userRepository;
        private final SemesterRepository semesterRepository;

        @Operation(summary = "Generate multiple PDF transcripts as a ZIP file", description = "Generates a ZIP file containing PDF transcripts for specified students and semesters. If student or semester IDs are not provided, it defaults to all students and all semesters. Accessible to ADMIN and TEACHER roles.", parameters = {
                        @Parameter(name = "studentIds", description = "List of student IDs to include in the batch. Optional.", example = "1,2,3"),
                        @Parameter(name = "semesterIds", description = "List of semester IDs to include. Optional.", example = "1,2"),
                        @Parameter(name = "universityYear", description = "The academic year for the transcripts. Optional.", example = "2023-2024"),
                        @Parameter(name = "universityId", description = "ID of the university for branding the transcript. Required.", required = true, example = "1")
        }, responses = {
                        @ApiResponse(responseCode = "200", description = "ZIP file generated successfully", content = @Content(mediaType = MediaType.APPLICATION_OCTET_STREAM_VALUE)),
                        @ApiResponse(responseCode = "400", description = "Bad Request, e.g., universityId is missing"),
                        @ApiResponse(responseCode = "401", description = "Unauthorized"),
                        @ApiResponse(responseCode = "403", description = "Forbidden, user does not have the required role"),
                        @ApiResponse(responseCode = "500", description = "Internal server error during PDF generation")
        })
        @GetMapping("/generate-multiple")
        public ResponseEntity<byte[]> generateMultipleTranscripts(
                        @RequestParam(required = false) List<Long> studentIds,
                        @RequestParam(required = false) List<Long> semesterIds,
                        @RequestParam(required = false) String universityYear,
                        @RequestParam Long universityId) {
                try {
                        if (studentIds == null || studentIds.isEmpty()) {
                                studentIds = userRepository.findByRole(Role.STUDENT)
                                                .stream().map(User::getId).toList();
                        }
                        if (semesterIds == null || semesterIds.isEmpty()) {
                                semesterIds = semesterRepository.findAll()
                                                .stream().map(Semester::getId).toList();
                        }

                        List<TranscriptPdfDto> transcripts = pdfGeneratorService.getTranscriptsByIds(studentIds,
                                        semesterIds, universityYear);

                        ByteArrayInputStream zipStream = pdfGeneratorService.generateTranscriptsBatch(transcripts,
                                        universityId);

                        HttpHeaders headers = new HttpHeaders();
                        headers.add("Content-Disposition", "attachment; filename=transcripts.zip");

                        return ResponseEntity
                                        .ok()
                                        .headers(headers)
                                        .body(zipStream.readAllBytes());

                } catch (Exception e) {
                        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
                }
        }

}