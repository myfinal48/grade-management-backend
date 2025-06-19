package com._projects.grade.util.excelExport;

import com._projects.grade.model.core.Grade;
import com._projects.grade.model.core.Transcript;
import com._projects.grade.repository.core.TranscriptRepository;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
public class ExcelExportUtilImpl implements ExcelExportUtil {

    private static final String[] HEADERS = {"Code UE", "Matière", "Note", "Crédits"};
    private final TranscriptRepository transcriptRepository;

    @Override
    public byte[] generateExcelTranscript(Long transcriptId)
            throws IOException {
        Transcript transcript = transcriptRepository.findById(transcriptId).orElseThrow();

        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            // Création de la feuille
            Sheet sheet = workbook.createSheet("Relevé de Notes");

            // Style des en-têtes
            CellStyle headerStyle = createHeaderStyle(workbook);

            // 1. En-tête du document
            createHeaderSection(sheet, transcript, transcript.getStudent().getFirstName()+transcript.getStudent().getLastName(), transcript.getSemester().getName(), headerStyle);

            // 2. Corps du tableau
            int rowNum = createTableHeader(sheet, headerStyle);
            for (Grade grade : transcript.getGrades()) {
                Row row = sheet.createRow(rowNum++);
                populateNoteRow(row, grade);
            }

            // 3. Pied de page avec moyenne
            createFooterSection(sheet, rowNum, transcript.getGeneraleAverage());

            // Ajustement automatique des colonnes
            autoSizeColumns(sheet);

            workbook.write(out);
            return out.toByteArray();
        }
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

    private void createHeaderSection(Sheet sheet, Transcript transcript,
                                     String etudiantNom, String semestreLibelle,
                                     CellStyle headerStyle) {

        // Ligne 1: Titre principal
        Row titleRow = sheet.createRow(0);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue("RELEVÉ DE NOTES - " + semestreLibelle.toUpperCase());
        titleCell.setCellStyle(headerStyle);
        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 3));

        // Ligne 2: Informations étudiant
        Row infoRow = sheet.createRow(1);
        infoRow.createCell(0).setCellValue("Étudiant: " + etudiantNom);
        infoRow.createCell(2).setCellValue("Date: " +
                transcript.getGenerationDate().format(DateTimeFormatter.ISO_DATE));
    }

    private int createTableHeader(Sheet sheet, CellStyle headerStyle) {
        Row headerRow = sheet.createRow(3);
        for (int i = 0; i < HEADERS.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(HEADERS[i]);
            cell.setCellStyle(headerStyle);
        }
        return 4; // Prochaine ligne disponible
    }

    private void populateNoteRow(Row row, Grade grade) {
        // Colonne 0 : code de l'UE issu de la Course liée
        row.createCell(0)
                .setCellValue(grade.getCourse().getCode());

        // Colonne 1 : nom de la matière issu de la Course liée
        row.createCell(1)
                .setCellValue(grade.getCourse().getName());

        // Colonne 2 : valeur de la note
        Cell noteCell = row.createCell(2);
        noteCell.setCellValue(grade.getValue());
        noteCell.setCellStyle(
                createNoteCellStyle(
                        row.getSheet().getWorkbook(),
                        grade.getValue()
                )
        );

        // Colonne 3 : crédits de la matière issu de la Course liée
        row.createCell(3)
                .setCellValue(grade.getCourse().getCredit());
    }

    private CellStyle createNoteCellStyle(Workbook workbook, Double valeur) {
        CellStyle style = workbook.createCellStyle();

        if (valeur < 10) {
            style.setFillForegroundColor(IndexedColors.RED.getIndex());
            style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            Font font = workbook.createFont();
            font.setColor(IndexedColors.WHITE.getIndex());
            style.setFont(font);
        } else if (valeur >= 16) {
            Font font = workbook.createFont();
            font.setColor(IndexedColors.DARK_GREEN.getIndex());
            font.setBold(true);
            style.setFont(font);
        }

        return style;
    }

    private void createFooterSection(Sheet sheet, int rowNum, Double moyenne) {
        Row footerRow = sheet.createRow(rowNum + 1);
        footerRow.createCell(0).setCellValue("MOYENNE GÉNÉRALE");

        Cell moyenneCell = footerRow.createCell(2);
        moyenneCell.setCellValue(moyenne);

        // Style pour la moyenne
        CellStyle style = sheet.getWorkbook().createCellStyle();
        Font font = sheet.getWorkbook().createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 12);
        style.setFont(font);
        style.setBorderTop(BorderStyle.MEDIUM);
        moyenneCell.setCellStyle(style);
    }

    private void autoSizeColumns(Sheet sheet) {
        for (int i = 0; i < HEADERS.length; i++) {
            sheet.autoSizeColumn(i);
        }
    }
}