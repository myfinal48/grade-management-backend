package com._projects.grade.dto.core;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * DTO pour les informations de l'université.
 * Utilisé pour les transferts côté client sans exposer les détails internes.
 */
@Data
public class UniversityInfoDto {
    private Long id;
    private String name;
    private String address;
    private String phone;
    private String website;
    private String logoUrl;
    private String fullUrl;
    private LocalDateTime urlExpiresAt;
}
