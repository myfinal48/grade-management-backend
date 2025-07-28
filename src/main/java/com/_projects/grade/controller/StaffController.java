package com._projects.grade.controller;

import com._projects.grade.model.security.Role;
import com._projects.grade.model.security.User;
import com._projects.grade.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("${api.prefix}/staff")
@RequiredArgsConstructor
public class StaffController {

    private final UserService userService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<List<User>> getAllStaff() {
        List<User> staff = userService.getAllUsers();
        return ResponseEntity.ok(staff);
    }

    @GetMapping("/{role}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<List<User>> getStaffByRole(@PathVariable Role role) {
        List<User> staff = userService.getUsersByRole(role);
        return ResponseEntity.ok(staff);
    }
}