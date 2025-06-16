package com._projects.grade.service.core;

import com._projects.grade.dto.core.MockNoteDto;
import com._projects.grade.dto.core.ReleveNoteDTO;
import com._projects.grade.model.core.MockNote;
import com._projects.grade.util.MockDataGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReleveNoteServiceImpl implements ReleveNoteService {

    private final MoyenneCalculator calculator;

    @Autowired
    public ReleveNoteServiceImpl(MoyenneCalculator calculator) {
        this.calculator = calculator;
    }

    @Override
    public ReleveNoteDTO genererReleveMock(Long etudiantId, Long semestreId) {
        // 1. Générer les notes mockées avec validation
        List<MockNote> mockNotes = MockDataGenerator.generateMockNotes().stream()
                .filter(note -> {
                    if (note.getCredit() == null) {
                        throw new IllegalStateException("Credit is null for: " + note.getMatiereName());
                    }
                    if (note.getValeur() == null) {
                        throw new IllegalStateException("Note value is null for: " + note.getMatiereName());
                    }
                    return true;
                })
                .collect(Collectors.toList());

        // 2. Convertir en NoteDto avec mentions (SYNTAXE CORRIGÉE)
        List<MockNoteDto> notesDto = mockNotes.stream()
                .map(note -> new MockNoteDto(
                        note.getCodeUe(),
                        note.getMatiereName(),
                        note.getValeur(),
                        note.getCredit(),  // 'credit' sans 's'
                        calculator.calculerMentionMatiere(note.getValeur())
                ))  // Parenthèse fermante CORRECTEMENT PLACÉE ici
                .collect(Collectors.toList());  // Collect en dehors du map

        // 3. Calculer les crédits validés avec sécurité
        int creditsValides = mockNotes.stream()
                .filter(note -> calculator.validerCredit(note.getValeur()))
                .mapToInt(note -> {
                    if (note.getCredit() == null) {
                        throw new IllegalStateException("Credit is null for: " + note.getMatiereName());
                    }
                    return note.getCredit();
                })
                .sum();

        // 4. Calculer les crédits totaux avec sécurité
        int totalCredits = mockNotes.stream()
                .mapToInt(note -> {
                    if (note.getCredit() == null) {
                        throw new IllegalStateException("Credit is null for: " + note.getMatiereName());
                    }
                    return note.getCredit();
                })
                .sum();

        // 5. Calculer la moyenne générale pondérée
        double moyenneGenerale = calculator.calculerMoyennePonderée(notesDto);

        // 6. Calculer mention et résultat généraux
        String mentionGenerale = calculator.calculerMentionGenerale(moyenneGenerale);
        String resultat = calculator.calculerResultat(moyenneGenerale);

        // 7. Construire le DTO complet
        return new ReleveNoteDTO(
                "Jean Mahamat",
                "2024CM001",
                "Informatique",
                "L3",
                "2024/2025",
                "S5",
                notesDto,
                totalCredits,
                creditsValides,
                moyenneGenerale,
                mentionGenerale,
                resultat,
                150,
                14.2,
                "Excellente performance en programmation. Continue sur cette voie !",
                "Pr. Moundou Abakar",
                LocalDate.now(),
                "Releve-L3-Inf-20242025-S5-2024CM001"
        );
    }
}