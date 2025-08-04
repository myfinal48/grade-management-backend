package com._projects.grade.controller.core;

import com._projects.grade.dto.core.MajorDTO;
import com._projects.grade.service.core.MajorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("${api.prefix}/majors")
@RequiredArgsConstructor
@Validated
public class MajorController {

    private final MajorService majorService;

    @Operation(summary = "Create a new major", 
              description = "Adds a new major to the system. This operation is restricted to ADMIN users only.",
              security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Major created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid data or duplicate major name"),
            @ApiResponse(responseCode = "403", description = "Access denied. Only ADMIN can create majors"),
            @ApiResponse(responseCode = "401", description = "Authentication required")
    })
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MajorDTO> createMajor(@Valid @RequestBody MajorDTO majorDTO) throws Exception{
        MajorDTO createdMajor = majorService.createMajor(majorDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdMajor);
    }

    @Operation(summary = "Get all majors", 
              description = "Fetches the list of all majors. Accessible by all authenticated users (ADMIN, TEACHER, STUDENT).",
              security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "List retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "No majors found"),
            @ApiResponse(responseCode = "401", description = "Authentication required")
    })
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<MajorDTO>> getAllMajors() throws Exception{
        return ResponseEntity.ok(majorService.getAllMajor());
    }

    @Operation(summary = "Get a major by ID", 
              description = "Fetches the details of a major by its ID. Accessible by all authenticated users (ADMIN, TEACHER, STUDENT).",
              security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Major found"),
            @ApiResponse(responseCode = "404", description = "Major not found"),
            @ApiResponse(responseCode = "401", description = "Authentication required")
    })
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<MajorDTO> getMajorById(@PathVariable("id") Long id) throws Exception{
        return ResponseEntity.ok(majorService.getMajorById(id));
    }

    @Operation(summary = "Update a major", 
              description = "Updates an existing major using its ID. This operation is restricted to ADMIN users only.",
              security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Major updated successfully"),
            @ApiResponse(responseCode = "404", description = "Major not found"),
            @ApiResponse(responseCode = "400", description = "Invalid or duplicate major name"),
            @ApiResponse(responseCode = "403", description = "Access denied. Only ADMIN can update majors"),
            @ApiResponse(responseCode = "401", description = "Authentication required")
    })
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MajorDTO> updateMajor(@PathVariable("id") Long id, @Valid @RequestBody MajorDTO updatedMajor) throws Exception{
        return ResponseEntity.ok(majorService.updateMajor(id, updatedMajor));
    }

    @Operation(summary = "Delete a major", 
              description = "Deletes a major by its ID. This operation is restricted to ADMIN users only.",
              security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Major deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Major not found"),
            @ApiResponse(responseCode = "403", description = "Access denied. Only ADMIN can delete majors"),
            @ApiResponse(responseCode = "401", description = "Authentication required")
    })
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteMajor(@PathVariable("id") Long id) throws Exception{
        majorService.deleteMajor(id);
        return ResponseEntity.noContent().build();
    }
}