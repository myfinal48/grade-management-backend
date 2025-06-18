package com._projects.grade.service.core;

import com._projects.grade.dto.core.TranscriptGradeDTO;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AverageCalculator {

    // Calcul de la moyenne générale pondérée par les crédits
    public double calculateWeightedAverage(List<TranscriptGradeDTO> grades) {
        double totalPoints = 0;
        int totalCredits = 0;

        for (TranscriptGradeDTO grade : grades) {
            totalPoints += grade.getValue() * grade.getCredit(); // Crédit = coefficient
            totalCredits += grade.getCredit();
        }

        return totalCredits > 0 ? Math.round((totalPoints / totalCredits) * 10.0) / 10.0 : 0;
    }

    public String calculateMentionMajor(double grade) {
        if (grade >= 18) return "Excellent";
        if (grade >= 16) return "Très Bien";
        if (grade >= 14) return "Bien";
        if (grade >= 12) return "Assez Bien";
        if(grade >= 10) return "Passable";
        return "Non Validé";
    }

    public String calculateGeneralMention(double average) {
        if (average >= 18) return "Excellent";
        if (average >= 16) return "Très Bien";
        if (average >= 14) return "Bien";
        if (average >= 12) return "Assez Bien";
        if(average >= 10) return "Passable";
        return "Insuffisant";
    }

    public String calculateResult(double average) {
        return average >= 10 ? "Admis" : "Ajourné";
    }

    public boolean validateCredit(double grade) {
        return grade >= 10;
    }
}

