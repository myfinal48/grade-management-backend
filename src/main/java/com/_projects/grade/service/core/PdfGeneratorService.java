package com._projects.grade.service.core;

import com._projects.grade.dto.core.TranscriptPdfDto;
import com._projects.grade.dto.core.GradeDto;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import org.apache.commons.compress.utils.IOUtils;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Service
public class PdfGeneratorService {

    public ByteArrayInputStream generateTranscriptPdf(TranscriptPdfDto dto) throws DocumentException {
        Document document = new Document(PageSize.A4, 36, 36, 46, 46);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            PdfWriter writer = PdfWriter.getInstance(document, out);
            document.open();

            // En-tête avec logo et infos université
            PdfPTable headerTable = new PdfPTable(2);
            headerTable.setWidthPercentage(100);
            headerTable.setWidths(new float[]{1, 4});

            // Logo
            InputStream logoStream = getClass().getClassLoader().getResourceAsStream("static/logo.png");
            if (logoStream != null) {
                Image logo = Image.getInstance(IOUtils.toByteArray(logoStream));
                logo.scaleToFit(76, 76);
                PdfPCell logoCell = new PdfPCell(logo, true);
                logoCell.setBorder(Rectangle.NO_BORDER);
                headerTable.addCell(logoCell);
            } else {
                headerTable.addCell("");
            }

            // Infos université
            Font universityFont = new Font(Font.FontFamily.HELVETICA, 11, Font.BOLD);
            Paragraph universityInfo = new Paragraph();
            universityInfo.add(new Chunk("PKFokam University of Excellence\n", universityFont));
            universityInfo.add("123 Tradex Emana, 69007 Yaoundé\n");
            universityInfo.add("Tel.: +237 6 21 14 53 92\n");
            universityInfo.add("www.univ-pkf.fr");

            PdfPCell infoCell = new PdfPCell(universityInfo);
            infoCell.setBorder(Rectangle.NO_BORDER);
            infoCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
            headerTable.addCell(infoCell);

            document.add(headerTable);
            document.add(new Paragraph("\n"));

            // Titre
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, Font.UNDERLINE);
            Paragraph title = new Paragraph("RELEVÉ DE NOTES UNIVERSITAIRE", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(15f);
            document.add(title);

            // Informations étudiant
            Font sectionFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11);
            Paragraph studentHeader = new Paragraph("INFORMATIONS DE L'ÉTUDIANT", sectionFont);
            studentHeader.setSpacingAfter(5f);
            document.add(studentHeader);

            PdfPTable infoTable = new PdfPTable(2);
            infoTable.setWidthPercentage(100);
            infoTable.setWidths(new float[]{1, 3});

            addInfoRow(infoTable, "Name:", dto.getStudentName());
            addInfoRow(infoTable, "Student ID:", dto.getStudentId());
            addInfoRow(infoTable, "Program:", dto.getProgram());
            addInfoRow(infoTable, "Level:", dto.getLevel());
            addInfoRow(infoTable, "Academic Year:", dto.getAcademicYear());
            addInfoRow(infoTable, "Semester:", dto.getSemester());

            document.add(infoTable);
            document.add(Chunk.NEWLINE);

            // Tableau des notes
            Paragraph notesHeader = new Paragraph("NOTES DU SEMESTRE", sectionFont);
            notesHeader.setSpacingAfter(5f);
            document.add(notesHeader);

            PdfPTable gradesTable = new PdfPTable(5);
            gradesTable.setWidthPercentage(100);
            gradesTable.setWidths(new float[]{1, 3, 1, 1, 2});

            addTableHeader(gradesTable, "Code UE");
            addTableHeader(gradesTable, "Matière");
            addTableHeader(gradesTable, "Crédits");
            addTableHeader(gradesTable, "Note/20");
            addTableHeader(gradesTable, "Mention");

            for (GradeDto grade : dto.getGrades()) {
                gradesTable.addCell(createCell(grade.getCourseCode()));
                gradesTable.addCell(createCell(grade.getSubject()));
                gradesTable.addCell(createCell(String.valueOf(grade.getCredits()), Element.ALIGN_CENTER));
                gradesTable.addCell(createCell(String.format("%.1f", grade.getGrade()), Element.ALIGN_CENTER));
                gradesTable.addCell(createCell(getMention(grade.getGrade()), Element.ALIGN_CENTER));
            }

            document.add(gradesTable);
            document.add(Chunk.NEWLINE);

            // Résultats du semestre
            Paragraph resultsHeader = new Paragraph("RÉSULTATS DU SEMESTRE", sectionFont);
            resultsHeader.setSpacingAfter(5f);
            document.add(resultsHeader);

            PdfPTable resultsTable = new PdfPTable(2);
            resultsTable.setWidthPercentage(100);
            resultsTable.setWidths(new float[]{1, 1});

            addInfoRow(resultsTable, "Enrolled Credits:", String.valueOf(dto.getEnrolledCredits()));
            addInfoRow(resultsTable, "Validated Credits:", String.valueOf(dto.getValidatedCredits()));
            addInfoRow(resultsTable, "Average:", String.format("%.1f/20", dto.getAverage()));
            addInfoRow(resultsTable, "Grade Level:", getMention(dto.getAverage()));

            document.add(resultsTable);

            // Appréciation
            Paragraph appreciation = new Paragraph("APPRÉCIATION DU COMITÉ PÉDAGOGIQUE", sectionFont);
            appreciation.setSpacingBefore(9f);
            document.add(appreciation);

            Paragraph comment = new Paragraph();
            comment.add(new Chunk("\"" + dto.getAppreciation() + "\"", FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 12)));
            comment.setIndentationLeft(19);
            document.add(comment);

            // Signature et date
            Paragraph signature = new Paragraph();
            signature.add(new Chunk("Signature du Responsable", sectionFont));
            signature.add(new Chunk("\n\n\n"));  // Espace pour la signature manuscrite
            signature.add(new Chunk("Date: " + new SimpleDateFormat("dd/MM/yyyy").format(new Date())));
            signature.setAlignment(Element.ALIGN_RIGHT);
            signature.setSpacingBefore(28f);
            document.add(signature);

            // Mentions légales
            Paragraph footer = new Paragraph();
            footer.add("______________________________________________________\n");
            footer.add("Relevé généré électroniquement - Cachet universitaire requis\n");
            footer.add("Référence: " + generateReference(dto));
            footer.setAlignment(Element.ALIGN_CENTER);
            footer.setSpacingBefore(18f);
            document.add(footer);

            document.close();
        } catch (Exception e) {
            throw new DocumentException("Erreur génération PDF", e);
        }

        return new ByteArrayInputStream(out.toByteArray());
    }

    private String getMention(double note) {
        if (note >= 16) return "Très Bien";
        if (note >= 14) return "Bien";
        if (note >= 12) return "Assez Bien";
        if (note >= 10) return "Passable";
        return "Échec";
    }

    private void addInfoRow(PdfPTable table, String label, String value) {
        Font labelFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11);
        Font valueFont = FontFactory.getFont(FontFactory.HELVETICA, 11);

        PdfPCell labelCell = createCell(label, labelFont);
        labelCell.setBackgroundColor(new BaseColor(220, 220, 220));
        
        table.addCell(labelCell);
        table.addCell(createCell(value, valueFont));
    }

    private void addTableHeader(PdfPTable table, String text) {
        Font font = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setBackgroundColor(new BaseColor(220, 220, 220));
        table.addCell(cell);
    }

    private PdfPCell createCell(String text) {
        return createCell(text, FontFactory.getFont(FontFactory.HELVETICA, 10), Element.ALIGN_LEFT);
    }

    private PdfPCell createCell(String text, int alignment) {
        return createCell(text, FontFactory.getFont(FontFactory.HELVETICA, 10), alignment);
    }

    private PdfPCell createCell(String text, Font font) {
        return createCell(text, font, Element.ALIGN_LEFT);
    }

    private PdfPCell createCell(String text, Font font, int alignment) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setHorizontalAlignment(alignment);
        cell.setPadding(4);
        return cell;
    }

    private String generateReference(TranscriptPdfDto dto) {
        return "Transcript-" +
                dto.getLevel() + "-" +
                dto.getProgram().substring(0, 3) + "-" +
                dto.getAcademicYear().replace("/", "") + "-" +
                dto.getSemester() + "-" +
                dto.getStudentId();
    }


    public ByteArrayInputStream generateTranscriptsBatch(List<TranscriptPdfDto> dtoList) throws DocumentException {
        try (ByteArrayOutputStream zipOut = new ByteArrayOutputStream();
             ZipOutputStream zipOutputStream = new ZipOutputStream(zipOut)) {

            for (TranscriptPdfDto dto : dtoList) {
                // Generate the PDF for this student
                ByteArrayInputStream pdfStream = generateTranscriptPdf(dto);
                
                // PDF file name in the ZIP
                String fileName = generatePdfFileName(dto);
                
                // Add the PDF to the ZIP
                ZipEntry zipEntry = new ZipEntry(fileName);
                zipOutputStream.putNextEntry(zipEntry);
                
                // Copy the PDF content to the ZIP
                byte[] buffer = new byte[1024];
                int bytesRead;
                while ((bytesRead = pdfStream.read(buffer)) != -1) {
                    zipOutputStream.write(buffer, 0, bytesRead);
                }
                
                zipOutputStream.closeEntry();
                pdfStream.close();
            }
            
            zipOutputStream.finish();
            return new ByteArrayInputStream(zipOut.toByteArray());
            
        } catch (Exception e) {
            throw new DocumentException("Error during PDF batch generation", e);
        }
    }


    private String generatePdfFileName(TranscriptPdfDto dto) {
        // Clean the name to avoid special characters in the file name
        String nameClean = dto.getStudentName()
                .replaceAll("[^a-zA-Z0-9\\-_\\s]", "")
                .replaceAll("\\s+", "_");
        
        return String.format("Transcript_%s_%s_%s_%s.pdf",
                nameClean,
                dto.getStudentId(),
                dto.getLevel(),
                dto.getSemester());
    }

    public List<TranscriptPdfDto> getAllTranscripts() {
        // Exemple statique pour tester (à remplacer par appel au repo ou service)
        return List.of(
                TranscriptPdfDto.builder()
                        .studentName("John Doe")
                        .studentId("12345")
                        .program("Computer Science")
                        .level("L2")
                        .academicYear("2024/2025")
                        .semester("S1")
                        .grades(List.of(
                                new GradeDto("UE101", "Algorithmique", 15.0, 6),
                                new GradeDto("UE102", "Maths discrètes", 13.5, 4)
                        ))
                        .average(14.2)
                        .enrolledCredits(30)
                        .validatedCredits(30)
                        .appreciation("Bon travail, continuez ainsi.")
                        .build()
        );
    }


}