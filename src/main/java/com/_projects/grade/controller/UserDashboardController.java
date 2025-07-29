package com._projects.grade.controller;

import com._projects.grade.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller for user dashboard operations.
 * Provides endpoints for user-specific dashboard information and statistics.
 */
@RestController
@RequestMapping("${api.prefix}/user/dashboard")
@RequiredArgsConstructor
@Tag(name = "user-dashboard-controller", description = "APIs for user dashboard operations")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('USER')")
public class UserDashboardController {

    private final DashboardService dashboardService;

    @Operation(
        summary = "Get user dashboard data",
        description = "Retrieves user-specific dashboard data including grades, courses, and other relevant information. " +
                    "Accessible only to authenticated users with USER role."
    )
    @GetMapping
    public ResponseEntity<Void> getUserDashboardData() {
        return ResponseEntity.ok().build();
    }
}