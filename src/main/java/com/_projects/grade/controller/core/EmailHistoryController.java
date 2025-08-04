package com._projects.grade.controller.core;

import com._projects.grade.model.core.EmailHistory;
import com._projects.grade.service.core.EmailHistoryService;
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

import java.util.List;
import jakarta.validation.Valid;

/**
 * Controller for managing email history records.
 * Provides endpoints for viewing and managing the history of sent emails.
 */
@RestController
@RequestMapping("${api.prefix}/emails/history")
@RequiredArgsConstructor
@Tag(name = "email-history-controller", description = "APIs for managing email history records")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
public class EmailHistoryController {
    private final EmailHistoryService emailHistoryService;

    @Operation(
            summary = "Get all email history records",
            description = "Retrieves a list of all email history records. Accessible only to ADMIN users.",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Successfully retrieved email history records",
                            content = @Content(schema = @Schema(implementation = EmailHistory.class, type = "array"))
                    ),
                    @ApiResponse(
                            responseCode = "403",
                            description = "Access denied. Requires ADMIN role"
                    )
            }
    )
    @GetMapping
    public ResponseEntity<List<EmailHistory>> getAllHistory() {
        return ResponseEntity.ok(emailHistoryService.getAllHistory());
    }

    @Operation(
            summary = "Delete an email history record",
            description = "Deletes a specific email history record by ID. Accessible only to ADMIN users.",
            parameters = {
                    @Parameter(
                            name = "id",
                            description = "ID of the email history record to delete",
                            required = true,
                            example = "1"
                    )
            },
            responses = {
                    @ApiResponse(
                            responseCode = "204",
                            description = "Email history record deleted successfully"
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "Email history record not found"
                    ),
                    @ApiResponse(
                            responseCode = "403",
                            description = "Access denied. Requires ADMIN role"
                    )
            }
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteHistory(
            @PathVariable Long id
    ) {
        emailHistoryService.deleteHistory(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Update an email history record",
            description = "Updates an existing email history record. Accessible only to ADMIN users.",
            parameters = {
                    @Parameter(
                            name = "id",
                            description = "ID of the email history record to update",
                            required = true,
                            example = "1"
                    )
            },
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Email history record updated successfully",
                            content = @Content(schema = @Schema(implementation = EmailHistory.class))
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Invalid input"
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "Email history record not found"
                    ),
                    @ApiResponse(
                            responseCode = "403",
                            description = "Access denied. Requires ADMIN role"
                    )
            }
    )
    @PutMapping("/{id}")
    public ResponseEntity<EmailHistory> updateHistory(
            @PathVariable Long id,
            @Valid @RequestBody EmailHistory updated
    ) {
        return ResponseEntity.ok(emailHistoryService.updateHistory(id, updated));
    }
}