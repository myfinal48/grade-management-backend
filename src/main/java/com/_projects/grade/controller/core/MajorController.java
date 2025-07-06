package com._projects.grade.controller.core;

import com._projects.grade.dto.core.MajorDTO;
import com._projects.grade.service.core.MajorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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

    @Operation(summary = "Create a new major", description = "Adds a new major and returns the updated list of all majors.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Major created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid data or duplicate major name"),
            @ApiResponse(responseCode = "404", description = "No programs exist in the system")
    })
    @PostMapping
    public ResponseEntity<MajorDTO> createMajor(@Valid @RequestBody MajorDTO majorDTO) throws Exception{
        MajorDTO createdMajor = majorService.createMajor(majorDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdMajor);
    }

    @Operation(summary = "Get all majors", description = "Fetches the list of all majors.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "List retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "No majors found")
    })
    @GetMapping
    public ResponseEntity<List<MajorDTO>> getAllMajors() throws Exception{
        return ResponseEntity.ok(majorService.getAllMajor());
    }

    @Operation(summary = "Get a major by ID", description = "Fetches the details of a major by its ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Major found"),
            @ApiResponse(responseCode = "404", description = "Major not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<MajorDTO> getMajorById(@PathVariable("id") Long id) throws Exception{
        return ResponseEntity.ok(majorService.getMajorById(id));
    }

    @Operation(summary = "Update a major", description = "Updates an existing major using its ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Major updated successfully"),
            @ApiResponse(responseCode = "404", description = "Major not found"),
            @ApiResponse(responseCode = "400", description = "Invalid or duplicate major name")
    })
    @PutMapping("/{id}")
    public ResponseEntity<MajorDTO> updateMajor(@PathVariable("id") Long id, @Valid @RequestBody MajorDTO updatedMajor) throws Exception{
        return ResponseEntity.ok(majorService.updateMajor(id, updatedMajor));
    }

    @Operation(summary = "Delete a major", description = "Deletes a major by its ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Major deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Major not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMajor(@PathVariable("id") Long id) throws Exception{
        majorService.deleteMajor(id);
        return ResponseEntity.noContent().build(); // HTTP 204 No Content
    }
}