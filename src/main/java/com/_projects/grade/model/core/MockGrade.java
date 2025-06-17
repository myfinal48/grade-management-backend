package com._projects.grade.model.core;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MockGrade {
    private Long majorId;
    private String codeUe;
    private String majorName;
    private Double value;
    private Integer credit;

    // Constructeur avec validation robuste
    public MockGrade(Long matiereId, String codeUe, String matiereName, Double value, Integer credit) {
        // Validation des paramètres obligatoires
        if (matiereId == null) {
            throw new IllegalArgumentException("matiereId cannot be null");
        }
        if (codeUe == null || codeUe.isBlank()) {
            throw new IllegalArgumentException("codeUe cannot be null or blank");
        }
        if (matiereName == null || matiereName.isBlank()) {
            throw new IllegalArgumentException("matiereName cannot be null or blank");
        }
        if (value == null) {
            throw new IllegalArgumentException("valeur cannot be null");
        }
        if (credit == null) {
            throw new IllegalArgumentException("credit cannot be null");
        }

        // Validation des valeurs numériques
        if (value < 0 || value > 20) {
            throw new IllegalArgumentException("valeur must be between 0 and 20");
        }
        if (credit <= 0) {
            throw new IllegalArgumentException("credit must be positive");
        }

        // Initialisation des champs
        this.majorId = matiereId;
        this.codeUe = codeUe;
        this.majorName = matiereName;
        this.value = value;
        this.credit = credit;
    }

    // Constructeur par défaut uniquement pour la désérialisation
    protected MockGrade() {
        // Réservé aux frameworks (Jackson, Hibernate, etc.)
    }
}