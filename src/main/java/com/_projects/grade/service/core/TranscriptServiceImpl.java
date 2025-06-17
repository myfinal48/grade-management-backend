package com._projects.grade.service.core;

import com._projects.grade.dto.core.MockGradeDTO;
import com._projects.grade.dto.core.TranscriptDTO;
import com._projects.grade.model.core.MockGrade;
import com._projects.grade.model.core.Transcript;
import com._projects.grade.repository.core.TranscriptRepository;
import com._projects.grade.util.MockDataGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TranscriptServiceImpl implements TranscriptService {

    private final AverageCalculator calculator;
    private final TranscriptRepository transcriptRepository;

    @Override
    public List<TranscriptDTO> generateStudentsTranscript() {
        // Simulation de 3 étudiants
        return Arrays.asList(
                generateTranscriptMock(1L, 5L),
                generateTranscriptMock(2L, 5L),
                generateTranscriptMock(3L, 5L)
        );
    }

    @Override
    public List<TranscriptDTO> generateTranscriptionByYear(Long studentId, String universityYear) {
        // Simule 2 semestres pour une année
        return Arrays.asList(
                generateTranscriptMock(studentId, 5L), // Semestre 1 (ex: S5)
                generateTranscriptMock(studentId, 6L)  // Semestre 2 (ex: S6)
        );
    }

    // Rendre genererReleveMock dynamique
    private String getStudentName(Long studentId) {
        Map<Long, String> names = Map.of(
                1L, "Jean Mahamat",
                2L, "Marie Dupont",
                3L, "Paul Martin"
        );
        return names.getOrDefault(studentId, "Étudiant Inconnu");
    }

    private String getRegistrationNumber(Long studentId) {
        Map<Long, String> registrationNumbers = Map.of(
                1L, "2024CM001",
                2L, "2024CM002",
                3L, "2024CM003"
        );
        return registrationNumbers.getOrDefault(studentId, "MAT-INCONNU");
    }

    @Override
    public List<TranscriptDTO> getTranscriptsFlexible(
            List<Long> studentIds,
            List<Long> semesterIds,
            String universityYear
    ) {
        if ((studentIds == null || studentIds.isEmpty()) &&
                (semesterIds == null || semesterIds.isEmpty()) &&
                universityYear == null) {
            // Cas 1: Tous les étudiants
            return generateStudentsTranscript();
        }

        if (universityYear != null) {
            // Cas 3: Par année
            return studentIds.stream()
                    .flatMap(id -> generateTranscriptionByYear(id, universityYear).stream())
                    .collect(Collectors.toList());
        }

        // Cas 2: Combinaison étudiant(s)-semestre(s)
        return studentIds.stream()
                .flatMap(studentId -> semesterIds.stream()
                        .map(semId -> generateTranscriptMock(studentId, semId)))
                .collect(Collectors.toList());
    }


    @Override
    public TranscriptDTO generateTranscriptMock(Long studentId, Long semesterId) {
        // 1. Générer les notes mockées avec validation
        List<MockGrade> mockGrades = MockDataGenerator.generateMockNotes().stream()
                .filter(grade -> {
                    if (grade.getCredit() == null) {
                        throw new IllegalStateException("Credit is null for: " + grade.getMajorName());
                    }
                    if (grade.getValue() == null) {
                        throw new IllegalStateException("Note value is null for: " + grade.getMajorName());
                    }
                    return true;
                })
                .collect(Collectors.toList());

        // 2. Convertir en NoteDto avec mentions (SYNTAXE CORRIGÉE)
        List<MockGradeDTO> gradesDTO = mockGrades.stream()
                .map(grade -> new MockGradeDTO(
                        grade.getCodeUe(),
                        grade.getMajorName(),
                        grade.getValue(),
                        grade.getCredit(),  // 'credit' sans 's'
                        calculator.calculateMentionMajor(grade.getValue())
                ))  // Parenthèse fermante CORRECTEMENT PLACÉE ici
                .collect(Collectors.toList());  // Collect en dehors du map

        // 3. Calculer les crédits validés avec sécurité
        int validecredits = mockGrades.stream()
                .filter(grade -> calculator.validateCredit(grade.getValue()))
                .mapToInt(grade-> {
                    if (grade.getCredit() == null) {
                        throw new IllegalStateException("Credit is null for: " + grade.getMajorName());
                    }
                    return grade.getCredit();
                })
                .sum();

        // 4. Calculer les crédits totaux avec sécurité
        int totalCredits = mockGrades.stream()
                .mapToInt(grade -> {
                    if (grade.getCredit() == null) {
                        throw new IllegalStateException("Credit is null for: " + grade.getMajorName());
                    }
                    return grade.getCredit();
                })
                .sum();

        // 5. Calculer la moyenne générale pondérée
        double generalAverage = calculator.calculateWeightedAverage(gradesDTO);

        // 6. Calculer mention et résultat généraux
        String generalMention = calculator.calculateGeneralMention(generalAverage);
        String result = calculator.calculateResult(generalAverage);

        // 7. Construire le DTO complet
        TranscriptDTO dto = new TranscriptDTO(
                getStudentName(studentId),
                getRegistrationNumber(studentId),
                "Informatique",
                "L3",
                "2024/2025",
                "S" + semesterId,
                gradesDTO,
                totalCredits,
                validecredits,
                generalAverage,
                generalMention,
                result,
                150,
                14.2,
                "Excellente performance",
                "Pr. Moundou Abakar",
                LocalDate.now(),
                "Releve-L3-Inf-20242025-S" + semesterId + "-" + getRegistrationNumber(studentId)
        );

// Sauvegarde en base (optionnel)
        Transcript transcript = new Transcript();
        transcript.setStudentId(studentId);
        transcript.setSemesterId(semesterId);
        transcript.setGenerationDate(LocalDate.now());
        transcript.setGeneraleAverage(generalAverage);
        transcriptRepository.save(transcript);

        return dto;


    }

}