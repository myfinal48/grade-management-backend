package com._projects.grade.dto.core;

import java.util.List;

public class ReleveNotePdfDto {
    private String nomEtudiant;
    private String matricule;
    private String filiere;
    private String niveau;
    private List<NoteDto> notes;
    private double moyenne;

    private String anneeUniversitaire;
    private String semestre;
    private int creditsInscrits;
    private int creditsValides;
    private int totalCreditsValides;
    private double moyenneCumulative;
    private String appreciation;

    // Constructeur
    public ReleveNotePdfDto(String nomEtudiant, String matricule, String filiere, String niveau,
                            List<NoteDto> notes, double moyenne,
                            String anneeUniversitaire, String semestre, int creditsInscrits,
                            int creditsValides, int totalCreditsValides, double moyenneCumulative,
                            String appreciation) {
        this.nomEtudiant = nomEtudiant;
        this.matricule = matricule;
        this.filiere = filiere;
        this.niveau = niveau;
        this.notes = notes;
        this.moyenne = moyenne;
        this.anneeUniversitaire = anneeUniversitaire;
        this.semestre = semestre;
        this.creditsInscrits = creditsInscrits;
        this.creditsValides = creditsValides;
        this.totalCreditsValides = totalCreditsValides;
        this.moyenneCumulative = moyenneCumulative;
        this.appreciation = appreciation;
    }

    // Getters corrects avec les bons types de retour
    public String getAnneeUniversitaire() {
        return anneeUniversitaire;
    }

    public String getSemestre() {
        return semestre;
    }

    public int getCreditsInscrits() {
        return creditsInscrits;
    }

    public int getCreditsValides() {
        return creditsValides;
    }

    public int getTotalCreditsValides() {
        return totalCreditsValides;
    }

    public double getMoyenneCumulative() {
        return moyenneCumulative;
    }

    public String getAppreciation() {
        return appreciation;
    }

    // Classe interne NoteDto
    public static class NoteDto {
        private String matiere;
        private double note;
        private int credits;
        private String codeUE;

        public NoteDto(String codeUE, String matiere, double note, int credits) {
            this.codeUE = codeUE;
            this.matiere = matiere;
            this.note = note;
            this.credits = credits;
        }

        // Getters corrects
        public String getCodeUE() {
            return codeUE;
        }

        public int getCredits() {
            return credits;
        }

        public String getMatiere() {
            return matiere;
        }

        public double getNote() {
            return note;
        }

        // Setters
        public void setMatiere(String matiere) {
            this.matiere = matiere;
        }

        public void setNote(double note) {
            this.note = note;
        }

        public void setCodeUE(String codeUE) {
            this.codeUE = codeUE;
        }

        public void setCredits(int credits) {
            this.credits = credits;
        }
    }

    // Getters & Setters principaux
    public String getNomEtudiant() {
        return nomEtudiant;
    }

    public void setNomEtudiant(String nomEtudiant) {
        this.nomEtudiant = nomEtudiant;
    }

    public String getMatricule() {
        return matricule;
    }

    public void setMatricule(String matricule) {
        this.matricule = matricule;
    }

    public String getFiliere() {
        return filiere;
    }

    public void setFiliere(String filiere) {
        this.filiere = filiere;
    }

    public String getNiveau() {
        return niveau;
    }

    public void setNiveau(String niveau) {
        this.niveau = niveau;
    }

    public List<NoteDto> getNotes() {
        return notes;
    }

    public void setNotes(List<NoteDto> notes) {
        this.notes = notes;
    }

    public double getMoyenne() {
        return moyenne;
    }

    public void setMoyenne(double moyenne) {
        this.moyenne = moyenne;
    }


}