package com._projects.grade.service.core;

import com._projects.grade.dto.core.TranscriptDTO;
import com._projects.grade.dto.core.TranscriptGradeDTO;
import com._projects.grade.model.core.Transcript;
import com._projects.grade.model.core.Grade;
import com._projects.grade.model.core.Semester;
import com._projects.grade.model.security.User;
import com._projects.grade.repository.core.TranscriptRepository;
import com._projects.grade.repository.security.UserRepository;
import com._projects.grade.repository.core.GradeRepository;
import com._projects.grade.repository.core.SemesterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TranscriptServiceImpl implements TranscriptService {
  private final UserRepository userRepository;
  private final GradeRepository gradeRepository;
  private final SemesterRepository semesterRepository;
  private final AverageCalculator calculator;
  private final TranscriptRepository transcriptRepository;

  @Override
  public List<TranscriptDTO> getTranscriptsFlexible(
      List<Long> studentIds,
      List<Long> semesterIds,
      String universityYear) {
    if (studentIds == null || studentIds.isEmpty()) {
      return List.of();
    }
    if (semesterIds == null || semesterIds.isEmpty()) {
      return List.of();
    }
    return studentIds.stream()
        .flatMap(studentId -> semesterIds.stream()
            .map(semesterId -> generateTranscript(studentId, semesterId)))
        .filter(transcript -> transcript.getGrades() != null && !transcript.getGrades().isEmpty())
        .collect(Collectors.toList());
  }

  public TranscriptDTO generateTranscript(Long studentId, Long semesterId) {
    User student = userRepository.findById(studentId).orElseThrow();
    Semester semester = semesterRepository.findById(semesterId).orElseThrow();
    List<Grade> grades = gradeRepository.findByStudentIdAndCourse_SemesterId(studentId, semesterId);

    // Conversion des notes en TranscriptGradeDTO
    List<TranscriptGradeDTO> gradesDTO = grades.stream().map(grade ->
        new TranscriptGradeDTO(
            grade.getCourse().getCode(),
            grade.getCourse().getName(),
            grade.getValue(),
            grade.getCourse().getCredit(),
            calculator.calculateMentionMajor(grade.getValue())
        )
    ).collect(Collectors.toList());

    int validCredits = grades.stream()
        .filter(grade -> calculator.validateCredit(grade.getValue()))
        .mapToInt(grade -> grade.getCourse().getCredit())
        .sum();
    int totalCredits = grades.stream()
        .mapToInt(grade -> grade.getCourse().getCredit())
        .sum();

    double generalAverage = calculator.calculateWeightedAverage(gradesDTO);
    String generalMention = calculator.calculateGeneralMention(generalAverage);
    String result = calculator.calculateResult(generalAverage);

    // Récupération du major de l'étudiant via le niveau du semestre
    String major = semester.getLevel().getMajor() != null ? semester.getLevel().getMajor().getName() : "Non spécifié";

    // Construction du DTO
    return new TranscriptDTO(
        student.getFirstName() + " " + student.getLastName(),
        student.getRegistrationNumber(),
        major,
        semester.getLevel().getName(),
        semester.getUniversityYear(),
        semester.getName(),
        gradesDTO,
        totalCredits,
        validCredits,
        generalAverage,
        generalMention,
        result,
        0, // totalCreditsValid (à calculer si cumulatif)
        0.0, // cumulativeAverage (à calculer si cumulatif)
        LocalDate.now(),
        "Releve-" + semester.getLevel().getName() + "-" + semester.getName() + "-" + student.getRegistrationNumber()
    );
  }
  @Override
  public List<TranscriptDTO> generateStudentsTranscript() {
    // Récupérer tous les étudiants
    List<User> students = userRepository.findAll();
    // Récupérer tous les semestres
    List<Semester> semesters = semesterRepository.findAll();
    
    return students.stream()
        .flatMap(student -> semesters.stream()
            .map(semester -> generateTranscript(student.getId(), semester.getId())))
        .collect(Collectors.toList());
  }

  @Override
  public List<TranscriptDTO> generateTranscriptionByYear(Long etudiantId, String anneeUniversitaire) {
    List<Semester> semesters = semesterRepository.findByUniversityYear(anneeUniversitaire);
    
    return semesters.stream()
        .map(semester -> generateTranscript(etudiantId, semester.getId()))
        .collect(Collectors.toList());
  }

  @Override
  public TranscriptDTO getTranscriptById(Long id) {
    return transcriptRepository.findByIdWithDetails(id)
            .map(this::convertToDTO)
            .orElse(null);
  }


  @Override
  public List<TranscriptDTO> getAllTranscripts() {
    return transcriptRepository.findAllWithDetails().stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
  }

  private TranscriptDTO convertToDTO(Transcript transcript) {
    User student = transcript.getStudent();
    Semester semester = transcript.getSemester();
    List<Grade> grades = transcript.getGrades();

    // Convertir les Grade en TranscriptGradeDTO
    List<TranscriptGradeDTO> gradesDTO = grades.stream()
            .map(grade -> new TranscriptGradeDTO(
                    grade.getCourse().getCode(),
                    grade.getCourse().getName(),
                    grade.getValue(),
                    grade.getCourse().getCredit(),
                    calculator.calculateMentionMajor(grade.getValue())
            ))
            .collect(Collectors.toList());

    int validCredits = grades.stream()
            .filter(grade -> calculator.validateCredit(grade.getValue()))
            .mapToInt(grade -> grade.getCourse().getCredit())
            .sum();
    int totalCredits = grades.stream()
            .mapToInt(grade -> grade.getCourse().getCredit())
            .sum();

    double generalAverage = calculator.calculateWeightedAverage(gradesDTO);
    String generalMention = calculator.calculateGeneralMention(generalAverage);
    String result = calculator.calculateResult(generalAverage);

    String major = semester.getLevel().getMajor() != null
            ? semester.getLevel().getMajor().getName()
            : "Non spécifié";

    return new TranscriptDTO(
            student.getFirstName() + " " + student.getLastName(),
            student.getRegistrationNumber(),
            major,
            semester.getLevel().getName(),
            semester.getUniversityYear(),
            semester.getName(),
            gradesDTO,
            totalCredits,
            validCredits,
            generalAverage,
            generalMention,
            result,
            0,   // totalCreditsValid (cumulatif - à compléter si nécessaire)
            0.0, // cumulativeAverage (cumulatif - à compléter si nécessaire)
            transcript.getGenerationDate(),
            "Releve-" + semester.getLevel().getName() + "-" +
                    semester.getName() + "-" + student.getRegistrationNumber()
    );
  }
}