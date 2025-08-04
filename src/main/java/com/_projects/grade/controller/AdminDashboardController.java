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
 * Controller for admin dashboard operations.
 * Provides endpoints for administrative dashboard statistics and overviews.
 */
@RestController
@RequestMapping("${api.prefix}/admin/dashboard")
@RequiredArgsConstructor
@Tag(name = "admin-dashboard-controller", description = "APIs for administrative dashboard operations")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
public class AdminDashboardController {

    private final DashboardService dashboardService;

    @Operation(
        summary = "Get dashboard statistics",
        description = "Retrieves key statistics and metrics for the admin dashboard. " +
                    "Accessible only to users with ADMIN role."
    )
    @GetMapping
    public ResponseEntity<Void> getDashboardStats() {
        return ResponseEntity.ok().build();
    }
}