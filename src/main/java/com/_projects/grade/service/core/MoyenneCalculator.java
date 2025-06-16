package com._projects.grade.service.core;

import com._projects.grade.dto.core.MockNoteDto;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class MoyenneCalculator {

    // Calcul de la moyenne générale pondérée par les crédits
    public double calculerMoyennePonderée(List<MockNoteDto> notes) {
        double totalPoints = 0;
        int totalCredits = 0;

        for (MockNoteDto note : notes) {
            totalPoints += note.getValeur() * note.getCredit(); // Crédit = coefficient
            totalCredits += note.getCredit();
        }

        return totalCredits > 0 ? Math.round((totalPoints / totalCredits) * 10.0) / 10.0 : 0;
    }

    public String calculerMentionMatiere(double note) {
        if (note >= 16) return "Excellent";
        if (note >= 14) return "Très Bien";
        if (note >= 12) return "Bien";
        if (note >= 10) return "Assez Bien";
        return "Non Validé";
    }

    public String calculerMentionGenerale(double moyenne) {
        if (moyenne >= 16) return "Excellent";
        if (moyenne >= 14) return "Très Bien";
        if (moyenne >= 12) return "Bien";
        if (moyenne >= 10) return "Assez Bien";
        return "Insuffisant";
    }

    public String calculerResultat(double moyenne) {
        return moyenne >= 10 ? "Admis" : "Ajourné";
    }

    public boolean validerCredit(double note) {
        return note >= 10;
    }
}

