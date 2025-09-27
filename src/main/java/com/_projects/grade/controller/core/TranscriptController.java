package com._projects.grade.controller.core;

import com._projects.grade.dto.core.TranscriptDTO;
import com._projects.grade.model.core.Semester;
import com._projects.grade.model.security.Role;
import com._projects.grade.model.security.User;
import com._projects.grade.repository.core.SemesterRepository;
import com._projects.grade.repository.security.UserRepository;
import com._projects.grade.service.core.TranscriptService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("${api.prefix}/transcription")
@Tag(name = "transcript-controller", description = "APIs for retrieving student transcripts")
@SecurityRequirement(name = "bearerAuth")
public class TranscriptController {

        private final TranscriptService transcriptService;
        private final UserRepository userRepository;
        private final SemesterRepository semesterRepository;

        @Operation(summary = "Get optimized transcripts", description = "Retrieves a list of transcripts based on optional filters for students, semesters, and academic year. If no filters are provided, it returns transcripts for all students and all semesters. This operation is restricted to ADMIN users.", parameters = {
                        @Parameter(name = "studentIds", description = "Optional list of student IDs to filter by.", example = "1,2,3"),
                        @Parameter(name = "semesterIds", description = "Optional list of semester IDs to filter by.", example = "1,2"),
                        @Parameter(name = "universityYear", description = "Optional academic year to filter by.", example = "2023-2024")
        }, responses = {
                        @ApiResponse(responseCode = "200", description = "Successfully retrieved transcripts", content = @Content(mediaType = "application/json", array = @io.swagger.v3.oas.annotations.media.ArraySchema(schema = @Schema(implementation = TranscriptDTO.class)))),
                        @ApiResponse(responseCode = "401", description = "Unauthorized"),
                        @ApiResponse(responseCode = "403", description = "Forbidden, user does not have the required role"),
                        @ApiResponse(responseCode = "500", description = "Internal server error")
        })
        @GetMapping
        @PreAuthorize("hasRole('ADMIN')")
        public ResponseEntity<List<TranscriptDTO>> getOptimizedTranscripts(
                        @RequestParam(required = false) List<Long> studentIds,
                        @RequestParam(required = false) List<Long> semesterIds,
                        @RequestParam(required = false) String universityYear) {
                if (studentIds == null || studentIds.isEmpty()) {
                        studentIds = userRepository.findByRole(Role.STUDENT)
                                        .stream().map(User::getId).toList();
                }
                if (semesterIds == null || semesterIds.isEmpty()) {
                        semesterIds = semesterRepository.findAll().stream().map(Semester::getId).toList();
                }
                List<TranscriptDTO> transcripts = transcriptService.getTranscriptsFlexible(studentIds, semesterIds,
                                universityYear);
                return ResponseEntity.ok(transcripts);
        }
}
