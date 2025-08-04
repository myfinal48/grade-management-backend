package com._projects.grade.controller.core;

import com._projects.grade.service.core.EmailService;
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
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * Controller for handling email-related operations.
 * Provides endpoints for sending emails with and without attachments.
 * Accessible only to users with appropriate permissions.
 */
@RestController
@RequestMapping("${api.prefix}/emails")
@RequiredArgsConstructor
@Tag(name = "email-controller", description = "APIs for sending emails with and without attachments")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
public class EmailController {

    private final EmailService emailService;

    @Operation(
            summary = "Send a simple email",
            description = "Sends a plain text email without attachments. Accessible to ADMIN and TEACHER roles.",
            parameters = {
                    @Parameter(
                            name = "to",
                            description = "Email address of the recipient",
                            required = true,
                            example = "etudiant@univ.edu"
                    ),
                    @Parameter(
                            name = "subject",
                            description = "Subject of the email",
                            required = true,
                            example = "Your transcript"
                    ),
                    @Parameter(
                            name = "body",
                            description = "Content of the message",
                            required = true,
                            example = "Hello, please find attached your transcript."
                    )
            }
    )
    @ApiResponse(responseCode = "200", description = "Email sent successfully", content = @Content(schema = @Schema(implementation = String.class)))
    @ApiResponse(responseCode = "500", description = "Failed to send email")
    @PostMapping("/simple")
    public ResponseEntity<String> sendSimpleEmail(
            @RequestParam String to,
            @RequestParam String subject,
            @RequestParam String body) {

        emailService.sendEmail(to, subject, body);
        return ResponseEntity.ok("Email sent successfully");
    }

    @Operation(
            summary = "Send an email with attachment",
            description = "Sends an email with a file attachment. Accessible to ADMIN and TEACHER roles.",
            parameters = {
                    @Parameter(
                            name = "to",
                            description = "Email address of the recipient",
                            required = true,
                            example = "etudiant@univ.edu"
                    ),
                    @Parameter(
                            name = "subject",
                            description = "Subject of the email",
                            required = true,
                            example = "Your transcript"
                    ),
                    @Parameter(
                            name = "body",
                            description = "Content of the message",
                            required = true,
                            example = "Please find attached your transcript."
                    ),
                    @Parameter(
                            name = "file",
                            description = "File to attach",
                            required = true
                    )
            }
    )
    @ApiResponse(responseCode = "200", description = "Email with attachment sent successfully", content = @Content(schema = @Schema(implementation = String.class)))
    @ApiResponse(responseCode = "400", description = "Invalid or missing file")
    @ApiResponse(responseCode = "500", description = "Failed to send email")
    @PostMapping(value = "/upload-attachment", consumes = "multipart/form-data")
    public ResponseEntity<String> sendEmailWithFile(
            @RequestParam String to,
            @RequestParam String subject,
            @RequestParam String body,
            @RequestPart("file") MultipartFile file) throws IOException {

        emailService.sendEmailWithAttachment(
                to,
                subject,
                body,
                file.getBytes(),
                file.getOriginalFilename()
        );
        return ResponseEntity.ok("Email with attachment sent successfully");
    }
}