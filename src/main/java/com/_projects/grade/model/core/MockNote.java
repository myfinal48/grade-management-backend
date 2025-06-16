package com._projects.grade.model.core;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MockNote {
    private Long matiereId;
    private String codeUe;
    private String matiereName;
    private Double valeur;
    private Integer credit;

    // Constructeur avec validation robuste
    public MockNote(Long matiereId, String codeUe, String matiereName, Double valeur, Integer credit) {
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
        if (valeur == null) {
            throw new IllegalArgumentException("valeur cannot be null");
        }
        if (credit == null) {
            throw new IllegalArgumentException("credit cannot be null");
        }

        // Validation des valeurs numériques
        if (valeur < 0 || valeur > 20) {
            throw new IllegalArgumentException("valeur must be between 0 and 20");
        }
        if (credit <= 0) {
            throw new IllegalArgumentException("credit must be positive");
        }

        // Initialisation des champs
        this.matiereId = matiereId;
        this.codeUe = codeUe;
        this.matiereName = matiereName;
        this.valeur = valeur;
        this.credit = credit;
    }

    // Constructeur par défaut uniquement pour la désérialisation
    protected MockNote() {
        // Réservé aux frameworks (Jackson, Hibernate, etc.)
    }
}