package com._projects.grade.controller.core;

import com._projects.grade.model.core.UniversityInfo;
import com._projects.grade.service.core.UniversityInfoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("${api.prefix}/university-info")
@RequiredArgsConstructor
@Tag(name = "university-info-controller", description = "Gestion des informations universitaires")
public class UniversityInfoController {

    private final UniversityInfoService universityInfoService;
    @Autowired
    private MinioClient minioClient;
    @Value("${minio.bucket-name}")
    private String minioBucket;
    @Value("${minio.url}")
    private String minioUrl;
    private static final String UPLOAD_DIR = "uploads/logos/";

    @GetMapping
    @Operation(summary = "Récupérer toutes les infos universitaires")
    public ResponseEntity<List<UniversityInfo>> getAllUniversityInfos() {
        return ResponseEntity.ok(universityInfoService.getAllUniversityInfos());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupérer les infos de l'université par son ID")
    public ResponseEntity<UniversityInfo> getUniversityInfoById(@PathVariable Long id) {
        try {
            UniversityInfo info = universityInfoService.getUniversityInfoById(id);
            return ResponseEntity.ok(info);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping(consumes = {"multipart/form-data", "application/octet-stream"})
    @Operation(summary = "Créer de nouvelles infos universitaires")
    public ResponseEntity<?> createUniversityInfo(
            @RequestPart("name") String name,
            @RequestPart("address") String address,
            @RequestPart("phone") String phone,
            @RequestPart("website") String website,
            @RequestPart(value = "logo", required = false) MultipartFile logoFile) {

        try {
            UniversityInfo info = new UniversityInfo();
            info.setName(name);
            info.setAddress(address);
            info.setPhone(phone);
            info.setWebsite(website);

            if (logoFile != null && !logoFile.isEmpty()) {
                String logoUrl = saveLogoFile(logoFile);
                info.setLogoUrl(logoUrl);
            }

            UniversityInfo created = universityInfoService.createUniversityInfo(info);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);

        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Erreur de traitement du fichier: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping(consumes = {"multipart/form-data", "application/octet-stream"})
    @Operation(summary = "Mettre à jour les infos universitaires")
    public ResponseEntity<?> updateUniversityInfo(
            @RequestParam("id") Long id,
            @RequestParam("name") String name,
            @RequestParam("address") String address,
            @RequestParam("phone") String phone,
            @RequestParam("website") String website,
            @RequestPart(value = "logo", required = false) MultipartFile logoFile) {

        try {
            UniversityInfo existing = universityInfoService.getUniversityInfoById(id);
            UniversityInfo info = new UniversityInfo();
            info.setId(id);
            info.setName(name);
            info.setAddress(address);
            info.setPhone(phone);
            info.setWebsite(website);

            if (logoFile != null && !logoFile.isEmpty()) {
                String logoUrl = saveLogoFile(logoFile);
                info.setLogoUrl(logoUrl);
            } else {
                info.setLogoUrl(existing.getLogoUrl());
            }

            UniversityInfo updated = universityInfoService.updateUniversityInfo(info);
            return ResponseEntity.ok(updated);

        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Erreur de traitement du fichier: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer les infos universitaires")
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
            throw new IOException("Erreur lors de l'upload MinIO: " + e.getMessage(), e);
        }
    }
}