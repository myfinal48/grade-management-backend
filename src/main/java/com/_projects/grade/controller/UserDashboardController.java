package com._projects.grade.controller;

import com._projects.grade.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("${api.prefix}/user/dashboard")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER')")
public class UserDashboardController {

    private final DashboardService dashboardService;

}