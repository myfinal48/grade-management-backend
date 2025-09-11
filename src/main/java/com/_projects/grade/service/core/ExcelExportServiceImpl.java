package com._projects.grade.service.core;

import com._projects.grade.dto.core.TranscriptDTO;
import com._projects.grade.dto.core.TranscriptGradeDTO;
import com._projects.grade.exceptions.ExcelExportException;
import com._projects.grade.model.core.Grade;
import com._projects.grade.model.core.Transcript;
import com._projects.grade.model.core.Semester;
import com._projects.grade.model.security.User;
import com._projects.grade.model.security.Role;
import com._projects.grade.repository.core.TranscriptRepository;
import com._projects.grade.repository.core.SemesterRepository;
import com._projects.grade.repository.security.UserRepository;
import com._projects.grade.service.core.ExcelExportService;
import com._projects.grade.service.core.TranscriptService;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExcelExportServiceImpl implements ExcelExportService {

    private static final String[] HEADERS = {"Code UE", "Matière", "Note", "Crédits"};

    private final TranscriptService transcriptService;
    private final UserRepository userRepository;
    private final SemesterRepository semesterRepository;

    @Override
    public byte[] generateTranscriptsExcel(
            List<Long> studentIds,
            List<Long> semesterIds,
            String universityYear) {

        // --- Validate inputs early and produce descriptive messages ---
        if (studentIds == null || studentIds.isEmpty()) {
            throw new IllegalArgumentException("studentIds is required and cannot be empty");
        }
        if (semesterIds == null || semesterIds.isEmpty()) {
            throw new IllegalArgumentException("semesterIds is required and cannot be empty");
        }

        // Check students existence and role
        List<User> students = userRepository.findAllById(studentIds);
        if (students.isEmpty()) {
            throw new IllegalArgumentException("No students found for the provided studentIds");
        }
        if (students.size() != studentIds.size()) {
            throw new IllegalArgumentException("Some studentIds do not exist");
        }
        boolean hasNonStudent = students.stream().anyMatch(u -> u.getRole() != Role.STUDENT);
        if (hasNonStudent) {
            throw new IllegalArgumentException("All provided user IDs must belong to students");
        }

        // Check semesters existence
        List<Semester> semesters = semesterRepository.findAllById(semesterIds);
        if (semesters.isEmpty()) {
            throw new IllegalArgumentException("No semesters found for the provided semesterIds");
        }
        if (semesters.size() != semesterIds.size()) {
            throw new IllegalArgumentException("Some semesterIds do not exist");
        }

        // Récupération des transcripts via le service
        List<TranscriptDTO> transcripts = transcriptService.getTranscriptsFlexible(
                studentIds, semesterIds, universityYear
        );

        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            if (transcripts.isEmpty()) {
                createEmptySheet(workbook);
            } else if (transcripts.size() == 1) {
                // Cas d'un seul transcript: une seule feuille avec nom complet
                createSingleTranscriptSheet(workbook, transcripts.get(0));
            } else {
                // Cas multiple: une feuille par transcript
                createMultiTranscriptSheets(workbook, transcripts);
            }

            workbook.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new ExcelExportException("Failed to generate Excel file: " + e.getMessage(), e);
        }
    }

    private void createEmptySheet(Workbook workbook) {
        Sheet sheet = workbook.createSheet("Aucun relevé");
        Row row = sheet.createRow(0);
        row.createCell(0).setCellValue("Aucun relevé de notes disponible");
    }

    private void createSingleTranscriptSheet(Workbook workbook, TranscriptDTO transcript) {
        String sheetName = "Relevé " + transcript.getRegisterNumber();
        Sheet sheet = workbook.createSheet(sheetName);
        fillTranscriptSheet(workbook, sheet, transcript);
    }

    private void createMultiTranscriptSheets(Workbook workbook, List<TranscriptDTO> transcripts) {
        for (TranscriptDTO transcript : transcripts) {
            String sheetName = generateSafeSheetName(transcript);
            Sheet sheet = workbook.createSheet(sheetName);
            fillTranscriptSheet(workbook, sheet, transcript);
        }
    }

    private String generateSafeSheetName(TranscriptDTO transcript) {
        String baseName = transcript.getRegisterNumber() + "_" + transcript.getSemester();
        return baseName.replaceAll("[\\\\/:*?\\[\\]]", "").substring(0, Math.min(baseName.length(), 31));
    }

    private void fillTranscriptSheet(Workbook workbook, Sheet sheet, TranscriptDTO transcript) {
        CellStyle headerStyle = createHeaderStyle(workbook);

        // 1. En-tête du document
        createHeaderSection(sheet, transcript, headerStyle);

        // 2. Informations étudiant et semestre
        createInfoSection(sheet, transcript);

        // 3. Tableau des notes
        int rowNum = createTableHeader(sheet, headerStyle);
        populateGradesTable(workbook, sheet, transcript, rowNum);

        // 4. Section des résultats
        createResultsSection(sheet, rowNum + transcript.getGrades().size() + 1, transcript);

        // Ajustement automatique des colonnes
        autoSizeColumns(sheet);
    }

    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.CENTER);
        return style;
    }

    private void createHeaderSection(Sheet sheet, TranscriptDTO transcript, CellStyle headerStyle) {
        // Titre principal
        Row titleRow = sheet.createRow(0);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue("RELEVÉ DE NOTES - " + transcript.getSemester().toUpperCase());
        titleCell.setCellStyle(headerStyle);
        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 3));
    }

    private void createInfoSection(Sheet sheet, TranscriptDTO transcript) {
        // Informations étudiant
        Row infoRow1 = sheet.createRow(1);
        infoRow1.createCell(0).setCellValue("Étudiant: " + transcript.getName());
        infoRow1.createCell(2).setCellValue("Matricule: " + transcript.getRegisterNumber());

        Row infoRow2 = sheet.createRow(2);
        infoRow2.createCell(0).setCellValue("Niveau: " + transcript.getLevel());
        infoRow2.createCell(2).setCellValue("Filière: " + transcript.getMajor());

        Row infoRow3 = sheet.createRow(3);
        infoRow3.createCell(0).setCellValue("Année universitaire: " + transcript.getUniversityYear());
        infoRow3.createCell(2).setCellValue("Date: " + transcript.getSignatureDate().format(DateTimeFormatter.ISO_DATE));
    }

    private int createTableHeader(Sheet sheet, CellStyle headerStyle) {
        Row headerRow = sheet.createRow(5);
        for (int i = 0; i < HEADERS.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(HEADERS[i]);
            cell.setCellStyle(headerStyle);
        }
        return 6;
    }

    private void populateGradesTable(Workbook workbook, Sheet sheet, TranscriptDTO transcript, int startRow) {
        int rowNum = startRow;
        for (TranscriptGradeDTO grade : transcript.getGrades()) {
            Row row = sheet.createRow(rowNum++);
            populateGradeRow(workbook, row, grade);
        }
    }

    private void populateGradeRow(Workbook workbook, Row row, TranscriptGradeDTO grade) {
        row.createCell(0).setCellValue(grade.getCode());
        row.createCell(1).setCellValue(grade.getMajorName());

        Cell noteCell = row.createCell(2);
        noteCell.setCellValue(grade.getValue());
        noteCell.setCellStyle(createGradeCellStyle(workbook, grade.getValue()));

        row.createCell(3).setCellValue(grade.getCredit());
    }

    private CellStyle createGradeCellStyle(Workbook workbook, Double value) {
        CellStyle style = workbook.createCellStyle();

        if (value < 10) {
            style.setFillForegroundColor(IndexedColors.RED.getIndex());
            style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            Font font = workbook.createFont();
            font.setColor(IndexedColors.WHITE.getIndex());
            style.setFont(font);
        } else if (value >= 16) {
            Font font = workbook.createFont();
            font.setColor(IndexedColors.DARK_GREEN.getIndex());
            font.setBold(true);
            style.setFont(font);
        }

        return style;
    }

    private void createResultsSection(Sheet sheet, int startRow, TranscriptDTO transcript) {
        int rowIndex = startRow;

        // Crédits
        Row creditsRow = sheet.createRow(rowIndex++);
        creditsRow.createCell(0).setCellValue("CRÉDITS INSCRITS:");
        creditsRow.createCell(1).setCellValue(transcript.getCreditsRegistered());

        Row validCreditsRow = sheet.createRow(rowIndex++);
        validCreditsRow.createCell(0).setCellValue("CRÉDITS VALIDÉS:");
        validCreditsRow.createCell(1).setCellValue(transcript.getCreditsValid());

        // Moyenne
        Row averageRow = sheet.createRow(rowIndex++);
        averageRow.createCell(0).setCellValue("MOYENNE GÉNÉRALE:");
        Cell averageCell = averageRow.createCell(1);
        averageCell.setCellValue(transcript.getAverageGenerale());

        // Mention
        Row mentionRow = sheet.createRow(rowIndex++);
        mentionRow.createCell(0).setCellValue("MENTION:");
        mentionRow.createCell(1).setCellValue(transcript.getGeneralMention());

        // Résultat
        Row resultRow = sheet.createRow(rowIndex);
        resultRow.createCell(0).setCellValue("RÉSULTAT:");
        resultRow.createCell(1).setCellValue(transcript.getResult());

        // Style pour la moyenne
        CellStyle boldStyle = sheet.getWorkbook().createCellStyle();
        Font boldFont = sheet.getWorkbook().createFont();
        boldFont.setBold(true);
        boldStyle.setFont(boldFont);
        averageCell.setCellStyle(boldStyle);
    }

    private void autoSizeColumns(Sheet sheet) {
        for (int i = 0; i < HEADERS.length; i++) {
            sheet.autoSizeColumn(i);
        }
    }
}