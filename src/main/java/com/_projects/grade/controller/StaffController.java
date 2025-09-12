package com._projects.grade.controller;

import com._projects.grade.model.security.Role;
import com._projects.grade.model.security.User;
import com._projects.grade.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Controller for staff-related operations.
 * Provides endpoints to retrieve staff information, accessible to users with ADMIN or USER roles.
 */
@RestController
@RequestMapping("${api.prefix}/staff")
@RequiredArgsConstructor
@Tag(name = "staff-controller", description = "APIs for retrieving staff information")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasAnyRole('ADMIN', 'STUDENT', 'TEACHER')")
public class StaffController {

    private final UserService userService;

    @Operation(
        summary = "Get all staff members",
        description = "Retrieves a list of all staff members in the system. " +
                    "Accessible to users with ADMIN, STUDENT or TEACHER roles.",
        responses = {
            @ApiResponse(
                responseCode = "200",
                description = "Successfully retrieved list of staff members",
                content = @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    array = @ArraySchema(schema = @Schema(implementation = User.class))
                )
            ),
            @ApiResponse(
                responseCode = "403",
                description = "Access denied. Requires ADMIN, STUDENT or TEACHER role"
            ),
            @ApiResponse(
                responseCode = "500",
                description = "Internal server error"
            )
        }
    )
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'STUDENT', 'TEACHER')")
    public ResponseEntity<List<User>> getAllStaff() {
        List<User> staff = userService.getAllUsers();
        return ResponseEntity.ok(staff);
    }

    @Operation(
        summary = "Get staff by role",
        description = "Retrieves a list of staff members filtered by their role. " +
                    "Accessible to users with ADMIN, STUDENT or TEACHER roles.",
        parameters = {
            @Parameter(
                name = "role",
                description = "Role to filter staff members by",
                required = true,
                example = "TEACHER"
            )
        },
        responses = {
            @ApiResponse(
                responseCode = "200",
                description = "Successfully retrieved list of staff members by role",
                content = @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    array = @ArraySchema(schema = @Schema(implementation = User.class))
                )
            ),
            @ApiResponse(
                responseCode = "400",
                description = "Invalid role provided"
            ),
            @ApiResponse(
                responseCode = "403",
                description = "Access denied. Requires ADMIN, STUDENT or TEACHER role"
            ),
            @ApiResponse(
                responseCode = "500",
                description = "Internal server error"
            )
        }
    )
    @GetMapping("/{role}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STUDENT', 'TEACHER')")
    public ResponseEntity<List<User>> getStaffByRole(
            @Parameter(description = "Role to filter staff members by", required = true, example = "TEACHER")
            @PathVariable Role role
    ) {
        List<User> staff = userService.getUsersByRole(role);
        return ResponseEntity.ok(staff);
    }
}