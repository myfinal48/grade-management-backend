package com._projects.grade.controller;

import com._projects.grade.dto.auth.RegisterRequest;
import com._projects.grade.dto.auth.UpdateUserRequestData;
import com._projects.grade.model.security.Role;
import com._projects.grade.model.security.User;
import com._projects.grade.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller for managing users with administrative privileges.
 * Provides CRUD operations for user management, accessible only to users with ADMIN role.
 */
@RestController
@RequestMapping("${api.prefix}/admin/users")
@RequiredArgsConstructor
@Tag(name = "admin-controller", description = "APIs for managing user accounts with administrative privileges")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {

    private final UserService userService;

    @Operation(
        summary = "Get all users",
        description = "Retrieves a list of all users in the system. Can be filtered by role. " +
                    "Accessible only to users with ADMIN role.",
        parameters = {
            @Parameter(
                name = "role",
                description = "Filter users by role (optional)",
                example = "STUDENT",
                required = false
            )
        }
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved list of users"),
        @ApiResponse(responseCode = "403", description = "Access denied. Requires ADMIN role"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping
    public ResponseEntity<List<User>> getAllUsers(
            @RequestParam(required = false) Role role
    ) throws Exception {
        List<User> users = (role == null) ? userService.getAllUsers() : userService.getUsersByRole(role);
        return ResponseEntity.ok(users);
    }

    @Operation(
        summary = "Get user by ID",
        description = "Retrieves detailed information about a specific user by their ID. " +
                    "Accessible only to users with ADMIN role."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved user"),
        @ApiResponse(responseCode = "404", description = "User not found"),
        @ApiResponse(responseCode = "403", description = "Access denied. Requires ADMIN role"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(
            @Parameter(description = "ID of the user to be retrieved", required = true, example = "1")
            @PathVariable Long id
    ) throws Exception {
        User user = userService.getUserById(id);
        return ResponseEntity.ok(user);
    }

    @Operation(
        summary = "Create a new user",
        description = "Creates a new user account with the provided details. " +
                    "Accessible only to users with ADMIN role."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "User created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input or email already exists"),
        @ApiResponse(responseCode = "403", description = "Access denied. Requires ADMIN role"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping
    public ResponseEntity<User> createUser(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "User details for the new account",
                required = true
            )
            @RequestBody RegisterRequest user
    ) throws Exception {
        System.out.println(">>> DIAGNOSTIC: createUser endpoint reached by authenticated user.");
         User createdUser = userService.createUser(user);
         return new ResponseEntity<>(createdUser, HttpStatus.CREATED);
    }

    @Operation(
        summary = "Update an existing user",
        description = "Updates the details of an existing user. Only accessible to users with ADMIN role."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "User updated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input"),
        @ApiResponse(responseCode = "404", description = "User not found"),
        @ApiResponse(responseCode = "403", description = "Access denied. Requires ADMIN role"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PutMapping("/{id}")
    public ResponseEntity<User> updateUser(
            @Parameter(description = "ID of the user to be updated", required = true, example = "1")
            @PathVariable Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "Updated user details",
                required = true
            )
            @RequestBody UpdateUserRequestData user
    ) throws Exception {
        User updatedUser = userService.updateUser(id, user);
        return ResponseEntity.ok(updatedUser);
    }

    @Operation(
        summary = "Delete a user",
        description = "Deletes a user account by ID. This action is irreversible. " +
                    "Accessible only to users with ADMIN role."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "User deleted successfully"),
        @ApiResponse(responseCode = "404", description = "User not found"),
        @ApiResponse(responseCode = "403", description = "Access denied. Requires ADMIN role"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(
            @Parameter(description = "ID of the user to be deleted", required = true, example = "1")
            @PathVariable Long id
    ) throws Exception {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
}