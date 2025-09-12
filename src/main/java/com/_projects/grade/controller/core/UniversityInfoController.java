package com._projects.grade.controller.core;

import com._projects.grade.model.core.UniversityInfo;
import com._projects.grade.service.core.UniversityInfoService;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com._projects.grade.dto.core.PresignedUrlResponse;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("${api.prefix}/university-info")
@RequiredArgsConstructor
@Tag(name = "university-info-controller", description = "APIs for managing university information")
@SecurityRequirement(name = "bearerAuth")
public class UniversityInfoController {

    private final UniversityInfoService universityInfoService;
    @Autowired
    private MinioClient minioClient;
    @Value("${minio.bucket-name}")
    private String minioBucket;
    @Value("${minio.url}")
    private String minioUrl;

    @GetMapping
    @Operation(summary = "Get all university information entries", description = "Retrieves a list of all university information entries. Accessible to all authenticated users.")
    @PreAuthorize("permitAll()")
    public ResponseEntity<List<UniversityInfo>> getAllUniversityInfos() {
        return ResponseEntity.ok(universityInfoService.getAllUniversityInfos());
    }

    @PostMapping("/logo/presigned-url")
    @Operation(
        summary = "Generate a presigned upload URL for a university logo",
        description = "Returns a presigned URL (valid 15 minutes) and object name to upload a logo directly to MinIO. Restricted to ADMIN users.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Presigned URL generated successfully", content = @Content(schema = @Schema(implementation = PresignedUrlResponse.class))),
            @ApiResponse(responseCode = "403", description = "Forbidden")
        }
    )
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PresignedUrlResponse> generateLogoUploadUrl(
        @Parameter(description = "Original file name (to preserve extension)") @RequestParam("filename") String filename
    ) {
        PresignedUrlResponse resp = universityInfoService.generateLogoUploadUrl(filename);
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get university information by ID", description = "Retrieves a single university information entry by its ID. Accessible to all authenticated users.")
    @PreAuthorize("permitAll()")
    public ResponseEntity<UniversityInfo> getUniversityInfoById(@PathVariable Long id) {
        try {
            UniversityInfo info = universityInfoService.getUniversityInfoById(id);
            return ResponseEntity.ok(info);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping(consumes = {MediaType.MULTIPART_FORM_DATA_VALUE, MediaType.APPLICATION_OCTET_STREAM_VALUE})
    @Operation(
            summary = "Create new university information",
            description = "Creates a new university information entry, including an optional logo upload. Restricted to ADMIN users.",
            responses = {
                    @ApiResponse(responseCode = "201", description = "University info created successfully", content = @Content(schema = @Schema(implementation = UniversityInfo.class))),
                    @ApiResponse(responseCode = "400", description = "Bad request or processing error"),
                    @ApiResponse(responseCode = "403", description = "Forbidden, user is not an ADMIN"),
                    @ApiResponse(responseCode = "500", description = "File processing error")
            }
    )
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createUniversityInfo(
            @Parameter(description = "Name of the university") @RequestPart("name") String name,
            @Parameter(description = "Address of the university") @RequestPart("address") String address,
            @Parameter(description = "Contact phone number") @RequestPart("phone") String phone,
            @Parameter(description = "Official website URL") @RequestPart("website") String website,
            @Parameter(description = "Logo file of the university") @RequestPart(value = "logo", required = false) MultipartFile logoFile,
            @Parameter(description = "Object key of the uploaded logo in MinIO (from presigned upload)") @RequestParam(value = "logoObjectName", required = false) String logoObjectName) {

        try {
            UniversityInfo info = new UniversityInfo();
            info.setName(name);
            info.setAddress(address);
            info.setPhone(phone);
            info.setWebsite(website);

            if (logoObjectName != null && !logoObjectName.isBlank()) {
                info.setLogoUrl(logoObjectName);
            } else if (logoFile != null && !logoFile.isEmpty()) {
                String logoUrl = saveLogoFile(logoFile);
                info.setLogoUrl(logoUrl);
            }

            UniversityInfo created = universityInfoService.createUniversityInfo(info);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);

        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error processing file: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping(consumes = {MediaType.MULTIPART_FORM_DATA_VALUE, MediaType.APPLICATION_OCTET_STREAM_VALUE})
    @Operation(
            summary = "Update university information",
            description = "Updates an existing university information entry. Restricted to ADMIN users.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "University info updated successfully", content = @Content(schema = @Schema(implementation = UniversityInfo.class))),
                    @ApiResponse(responseCode = "400", description = "Bad request or processing error"),
                    @ApiResponse(responseCode = "403", description = "Forbidden, user is not an ADMIN"),
                    @ApiResponse(responseCode = "404", description = "University info not found"),
                    @ApiResponse(responseCode = "500", description = "File processing error")
            }
    )
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateUniversityInfo(
            @Parameter(description = "ID of the university info to update") @RequestParam("id") Long id,
            @Parameter(description = "New name of the university") @RequestParam("name") String name,
            @Parameter(description = "New address of the university") @RequestParam("address") String address,
            @Parameter(description = "New contact phone number") @RequestParam("phone") String phone,
            @Parameter(description = "New official website URL") @RequestParam("website") String website,
            @Parameter(description = "New logo file of the university") @RequestPart(value = "logo", required = false) MultipartFile logoFile,
            @Parameter(description = "Object key of the uploaded logo in MinIO (from presigned upload)") @RequestParam(value = "logoObjectName", required = false) String logoObjectName) {

        try {
            UniversityInfo existing = universityInfoService.getUniversityInfoById(id);
            UniversityInfo info = new UniversityInfo();
            info.setId(id);
            info.setName(name);
            info.setAddress(address);
            info.setPhone(phone);
            info.setWebsite(website);

            if (logoObjectName != null && !logoObjectName.isBlank()) {
                info.setLogoUrl(logoObjectName);
            } else if (logoFile != null && !logoFile.isEmpty()) {
                String logoUrl = saveLogoFile(logoFile);
                info.setLogoUrl(logoUrl);
            } else {
                info.setLogoUrl(existing.getLogoUrl());
            }

            UniversityInfo updated = universityInfoService.updateUniversityInfo(info);
            return ResponseEntity.ok(updated);

        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error processing file: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete university information", description = "Deletes a university information entry by its ID. Restricted to ADMIN users.")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteUniversityInfo(@PathVariable Long id) {
        boolean deleted = universityInfoService.deleteUniversityInfo(id);
        return deleted
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    private String saveLogoFile(MultipartFile file) throws IOException {
        try {
            String originalFilename = file.getOriginalFilename();
            String fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
            String newFilename = java.util.UUID.randomUUID() + fileExtension;

            minioClient.putObject(
                PutObjectArgs.builder()
                    .bucket(minioBucket)
                    .object("logos/" + newFilename)
                    .stream(file.getInputStream(), file.getSize(), -1)
                    .contentType(file.getContentType())
                    .build()
            );
            return minioUrl.replaceAll("/$","") + "/" + minioBucket + "/logos/" + newFilename;
        } catch (Exception e) {
            throw new IOException("Error during MinIO upload: " + e.getMessage(), e);
        }
    }
}