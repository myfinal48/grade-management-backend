package com._projects.grade.service.core;

import com._projects.grade.dto.core.ReleveNotePdfDto;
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

    public ByteArrayInputStream generateRelevePdf(ReleveNotePdfDto dto) throws DocumentException {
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
            universityInfo.add(new Chunk("UNIVERSITÉ PKFokam of excelence\n", universityFont));
            universityInfo.add("123 Tradex Emana, 69007 Yaoundé\n");
            universityInfo.add("Tél.: +237 6 21 14 53 92\n");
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

            addInfoRow(infoTable, "Nom:", dto.getNomEtudiant());
            addInfoRow(infoTable, "Matricule:", dto.getMatricule());
            addInfoRow(infoTable, "Filière:", dto.getFiliere());
            addInfoRow(infoTable, "Niveau:", dto.getNiveau());
            addInfoRow(infoTable, "Année Universitaire:", dto.getAnneeUniversitaire());
            addInfoRow(infoTable, "Semestre:", dto.getSemestre());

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

            for (ReleveNotePdfDto.NoteDto note : dto.getNotes()) {
                gradesTable.addCell(createCell(note.getCodeUE()));
                gradesTable.addCell(createCell(note.getMatiere()));
                gradesTable.addCell(createCell(String.valueOf(note.getCredits()), Element.ALIGN_CENTER));
                gradesTable.addCell(createCell(String.format("%.1f", note.getNote()), Element.ALIGN_CENTER));
                gradesTable.addCell(createCell(getMention(note.getNote()), Element.ALIGN_CENTER));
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

            addInfoRow(resultsTable, "Crédits Inscrits:", String.valueOf(dto.getCreditsInscrits()));
            addInfoRow(resultsTable, "Crédits Validés:", String.valueOf(dto.getCreditsValides()));
            addInfoRow(resultsTable, "Moyenne:", String.format("%.1f/20", dto.getMoyenne()));
            addInfoRow(resultsTable, "Mention:", getMention(dto.getMoyenne()));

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

    private String generateReference(ReleveNotePdfDto dto) {
        return "Releve-" +
                dto.getNiveau() + "-" +
                dto.getFiliere().substring(0, 3) + "-" +
                dto.getAnneeUniversitaire().replace("/", "") + "-" +
                dto.getSemestre() + "-" +
                dto.getMatricule();
    }

    /**
     * Génère plusieurs relevés de notes en lot et les retourne dans un fichier ZIP
     * @param dtoList Liste des données pour chaque relevé
     * @return ByteArrayInputStream contenant le fichier ZIP avec tous les PDFs
     * @throws DocumentException En cas d'erreur lors de la génération
     */
    public ByteArrayInputStream generateRelevesBatch(List<ReleveNotePdfDto> dtoList) throws DocumentException {
        try (ByteArrayOutputStream zipOut = new ByteArrayOutputStream();
             ZipOutputStream zipOutputStream = new ZipOutputStream(zipOut)) {

            for (ReleveNotePdfDto dto : dtoList) {
                // Génère le PDF pour cet étudiant
                ByteArrayInputStream pdfStream = generateRelevePdf(dto);
                
                // Nom du fichier PDF dans le ZIP
                String fileName = generatePdfFileName(dto);
                
                // Ajoute le PDF au ZIP
                ZipEntry zipEntry = new ZipEntry(fileName);
                zipOutputStream.putNextEntry(zipEntry);
                
                // Copie le contenu du PDF dans le ZIP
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
            throw new DocumentException("Erreur lors de la génération du batch de PDFs", e);
        }
    }

    /**
     * Génère le nom du fichier PDF basé sur les informations de l'étudiant
     * @param dto Données de l'étudiant
     * @return Nom du fichier formaté
     */
    private String generatePdfFileName(ReleveNotePdfDto dto) {
        // Nettoie le nom pour éviter les caractères spéciaux dans le nom de fichier
        String nomClean = dto.getNomEtudiant()
                .replaceAll("[^a-zA-Z0-9\\-_\\s]", "")
                .replaceAll("\\s+", "_");
        
        return String.format("Releve_%s_%s_%s_%s.pdf",
                nomClean,
                dto.getMatricule(),
                dto.getNiveau(),
                dto.getSemestre());
    }
}