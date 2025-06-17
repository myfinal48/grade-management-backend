package com._projects.grade.service.core;

import com._projects.grade.dto.core.MockNoteDto;
import com._projects.grade.dto.core.ReleveNoteDTO;
import com._projects.grade.model.core.MockNote;
import com._projects.grade.util.MockDataGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReleveNoteServiceImpl implements ReleveNoteService {

    private final MoyenneCalculator calculator;

    @Autowired
    public ReleveNoteServiceImpl(MoyenneCalculator calculator) {
        this.calculator = calculator;
    }

    @Override
    public List<ReleveNoteDTO> genererRelevesTousEtudiants() {
        // Simulation de 3 étudiants
        return Arrays.asList(
                genererReleveMock(1L, 5L),
                genererReleveMock(2L, 5L),
                genererReleveMock(3L, 5L)
        );
    }

    @Override
    public List<ReleveNoteDTO> genererRelevesParAnnee(Long etudiantId, String anneeUniversitaire) {
        // Simule 2 semestres pour une année
        return Arrays.asList(
                genererReleveMock(etudiantId, 5L), // Semestre 1 (ex: S5)
                genererReleveMock(etudiantId, 6L)  // Semestre 2 (ex: S6)
        );
    }

    // Rendre genererReleveMock dynamique
    private String getNomEtudiant(Long etudiantId) {
        Map<Long, String> noms = Map.of(
                1L, "Jean Mahamat",
                2L, "Marie Dupont",
                3L, "Paul Martin"
        );
        return noms.getOrDefault(etudiantId, "Étudiant Inconnu");
    }

    private String getMatricule(Long etudiantId) {
        Map<Long, String> matricules = Map.of(
                1L, "2024CM001",
                2L, "2024CM002",
                3L, "2024CM003"
        );
        return matricules.getOrDefault(etudiantId, "MAT-INCONNU");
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
                getNomEtudiant(etudiantId),
                getMatricule(etudiantId),
                "Informatique",
                "L3",
                "2024/2025",
                "S" + semestreId,
                notesDto,
                totalCredits,
                creditsValides,
                moyenneGenerale,
                mentionGenerale,
                resultat,
                150,
                14.2,
                "Excellente performance",
                "Pr. Moundou Abakar",
                LocalDate.now(),
                "Releve-L3-Inf-20242025-S" + semestreId + "-" + getMatricule(etudiantId)
        );
    }
}