package com._projects.grade.service.core;

import com._projects.grade.dto.core.GradeDto;
import com._projects.grade.dto.core.TranscriptPdfDto;
import com._projects.grade.repository.core.TranscriptRepository;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import org.springframework.messaging.support.AbstractSubscribableChannel;
import org.springframework.stereotype.Service;
import com._projects.grade.dto.core.TranscriptDTO;
import com._projects.grade.repository.security.UserRepository;
import com._projects.grade.repository.core.SemesterRepository;
import com._projects.grade.model.security.Role;
import com._projects.grade.model.security.User;
import com._projects.grade.model.core.Semester;
import io.minio.MinioClient;
import io.minio.GetPresignedObjectUrlArgs;
import io.minio.http.Method;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import java.net.URL;


@Service
public class PdfGeneratorService {

    private final TranscriptRepository transcriptRepository;
    private final TranscriptService transcriptService;
    private final UserRepository userRepository;
    private final SemesterRepository semesterRepository;
    private final UniversityInfoService universityInfoService;
    private final AbstractSubscribableChannel clientOutboundChannel;
    @Autowired
    private MinioClient minioClient;
    @Value("${minio.bucket-name}")
    private String minioBucket;

    // ✅ Injection du repository via constructeur
    public PdfGeneratorService(TranscriptRepository transcriptRepository, TranscriptService transcriptService, UserRepository userRepository, SemesterRepository semesterRepository, UniversityInfoService universityInfoService, AbstractSubscribableChannel clientOutboundChannel) {
        this.transcriptRepository = transcriptRepository;
        this.transcriptService = transcriptService;
        this.userRepository = userRepository;
        this.semesterRepository = semesterRepository;
        this.universityInfoService = universityInfoService;
        this.clientOutboundChannel = clientOutboundChannel;
    }

    // Nouvelle version : accepte l'ID d'université
    public ByteArrayInputStream generateTranscriptPdf(TranscriptPdfDto dto, Long universityId) throws DocumentException {
        Document document = new Document(PageSize.A4, 36, 36, 46, 46);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            PdfWriter writer = PdfWriter.getInstance(document, out);
            document.open();

            // Récupération des infos université dynamiquement selon l'ID
            var universityInfo = (universityId != null)
                    ? universityInfoService.getUniversityInfoById(universityId)
                    : universityInfoService.getUniversityInfo();

            // En-tête
            PdfPTable headerTable = new PdfPTable(2);
            headerTable.setWidthPercentage(100);
            headerTable.setWidths(new float[]{1, 4});

            // Gestion du logo dynamique avec logging détaillé
            System.out.println("=== DEBUG LOGO ===");
            System.out.println("UniversityInfo: " + (universityInfo != null ? "present" : "null"));
            if (universityInfo != null) {
                System.out.println("LogoUrl: '" + universityInfo.getLogoUrl() + "'");
                System.out.println("FullUrl: '" + universityInfo.getFullUrl() + "'");
                System.out.println("MinioBucket: '" + minioBucket + "'");
            }

            if (universityInfo != null && (
                    (universityInfo.getFullUrl() != null && !universityInfo.getFullUrl().isEmpty()) ||
                    (universityInfo.getLogoUrl() != null && !universityInfo.getLogoUrl().isEmpty())
            )) {
                java.io.InputStream logoStream = null;
                String usedPath = "none";
                try {
                    // 0) Préférer l'URL présignée fournie par UniversityInfoService (fullUrl) si présente
                    if (universityInfo.getFullUrl() != null && !universityInfo.getFullUrl().isEmpty()) {
                        try {
                            System.out.println("Trying fullUrl: " + universityInfo.getFullUrl());
                            logoStream = new URL(universityInfo.getFullUrl()).openStream();
                            usedPath = "fullUrl";
                            System.out.println("SUCCESS: fullUrl opened");
                        } catch (Exception e) {
                            System.out.println("FAILED fullUrl: " + e.getMessage());
                            logoStream = null;
                        }
                    }

                    // 1) Sinon, utiliser logoUrl en mode robuste
                    if (logoStream == null && universityInfo.getLogoUrl() != null && !universityInfo.getLogoUrl().isEmpty()) {
                        String logoUrl = universityInfo.getLogoUrl().trim();
                        System.out.println("Trying logoUrl: '" + logoUrl + "'");

                        boolean isHttp = logoUrl.startsWith("http://") || logoUrl.startsWith("https://");
                        if (isHttp) {
                            try {
                                System.out.println("Opening as HTTP URL");
                                logoStream = new URL(logoUrl).openStream();
                                usedPath = "http_direct";
                                System.out.println("SUCCESS: HTTP URL opened");
                            } catch (Exception e) {
                                System.out.println("FAILED HTTP: " + e.getMessage());
                            }
                        } else {
                            // Traiter comme object key MinIO
                            String objectName = logoUrl;
                            if (objectName.startsWith(minioBucket + "/")) {
                                objectName = objectName.substring(minioBucket.length() + 1);
                            }
                            objectName = objectName.replaceFirst("^/+", "");
                            System.out.println("Treating as MinIO object: '" + objectName + "'");

                            try {
                                String presignedUrl = minioClient.getPresignedObjectUrl(
                                    GetPresignedObjectUrlArgs.builder()
                                        .method(Method.GET)
                                        .bucket(minioBucket)
                                        .object(objectName)
                                        .expiry(60 * 10)
                                        .build()
                                );
                                System.out.println("Generated presigned URL: " + presignedUrl);
                                logoStream = new URL(presignedUrl).openStream();
                                usedPath = "minio_presigned";
                                System.out.println("SUCCESS: MinIO presigned opened");
                            } catch (Exception minioEx) {
                                System.out.println("FAILED MinIO: " + minioEx.getMessage());
                                // Fallback: chemin local
                                try {
                                    java.nio.file.Path logoPath = java.nio.file.Paths.get(logoUrl);
                                    System.out.println("Trying local path: " + logoPath);
                                    if (java.nio.file.Files.exists(logoPath)) {
                                        logoStream = java.nio.file.Files.newInputStream(logoPath);
                                        usedPath = "local_file";
                                        System.out.println("SUCCESS: Local file opened");
                                    } else {
                                        System.out.println("FAILED: Local file does not exist");
                                    }
                                } catch (Exception localEx) {
                                    System.out.println("FAILED local: " + localEx.getMessage());
                                }
                            }
                        }
                    }

                    if (logoStream != null) {
                        try {
                            System.out.println("Creating Image from stream (path: " + usedPath + ")");
                            byte[] imageBytes = org.apache.commons.compress.utils.IOUtils.toByteArray(logoStream);
                            System.out.println("Image bytes length: " + imageBytes.length);

                            Image logo = Image.getInstance(imageBytes);
                            logo.scaleToFit(55, 55);
                            PdfPCell logoCell = new PdfPCell(logo, true);
                            logoCell.setBorder(Rectangle.NO_BORDER);
                            headerTable.addCell(logoCell);
                            System.out.println("SUCCESS: Logo added to PDF");
                        } catch (Exception imageEx) {
                            System.out.println("FAILED creating Image: " + imageEx.getMessage());
                            imageEx.printStackTrace();
                            headerTable.addCell("");
                        } finally {
                            try { logoStream.close(); } catch (Exception ignore) { }
                        }
                    } else {
                        System.out.println("No logo stream available - adding empty cell");
                        headerTable.addCell("");
                    }
                } catch (Exception e) {
                    System.out.println("OUTER EXCEPTION: " + e.getMessage());
                    e.printStackTrace();
                    headerTable.addCell("");
                }
            } else {
                System.out.println("No logo info available - adding empty cell");
                headerTable.addCell("");
            }
            System.out.println("=== END DEBUG LOGO ===");

            Font universityFont = new Font(Font.FontFamily.HELVETICA, 11, Font.BOLD);
            Paragraph universityInfoParagraph = new Paragraph();
            if (universityInfo != null) {
                universityInfoParagraph.add(new Chunk(universityInfo.getName() + "\n", universityFont));
                universityInfoParagraph.add(universityInfo.getAddress() + "\n");
                universityInfoParagraph.add("Tel.: " + universityInfo.getPhone() + "\n");
                universityInfoParagraph.add(universityInfo.getWebsite());
            } else {
                universityInfoParagraph.add(new Chunk("Nom Université inconnu\n", universityFont));
            }

            PdfPCell infoCell = new PdfPCell(universityInfoParagraph);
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

            // Infos étudiant
            Font sectionFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11);
            document.add(new Paragraph("INFORMATIONS DE L'ÉTUDIANT", sectionFont));
            document.add(new Paragraph("\n"));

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
            document.add(new Paragraph("NOTES DU SEMESTRE", sectionFont));
            document.add(new Paragraph("\n"));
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

            // Résultats
            document.add(new Paragraph("RÉSULTATS DU SEMESTRE", sectionFont));
            document.add(new Paragraph("\n"));
            PdfPTable resultsTable = new PdfPTable(2);
            resultsTable.setWidthPercentage(100);
            resultsTable.setWidths(new float[]{1, 3});
            addInfoRow(resultsTable, "Enrolled Credits:", String.valueOf(dto.getEnrolledCredits()));
            addInfoRow(resultsTable, "Validated Credits:", String.valueOf(dto.getValidatedCredits()));
            addInfoRow(resultsTable, "Average:", String.format("%.1f/20", dto.getAverage()));
            addInfoRow(resultsTable, "Grade Level:", getMention(dto.getAverage()));
            document.add(resultsTable);

            // Appréciation
            Paragraph appreciation = new Paragraph("APPRÉCIATION DU COMITÉ PÉDAGOGIQUE", sectionFont);
            appreciation.setSpacingBefore(9f);
            document.add(appreciation);

            Paragraph comment = new Paragraph("\"" + dto.getAppreciation() + "\"",
                    FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 12));
            comment.setIndentationLeft(19);
            document.add(comment);

            // Signature
            Paragraph signature = new Paragraph();
            signature.add(new Chunk("Signature du Responsable", sectionFont));
            signature.add(new Chunk("Date: " + new SimpleDateFormat("dd/MM/yyyy").format(new Date())));
            signature.setAlignment(Element.ALIGN_RIGHT);
            signature.setSpacingBefore(28f);
            document.add(signature);

            // Footer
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

    private String getMention(double grade) {
        if (grade >= 16) return "Très Bien";
        if (grade >= 14) return "Bien";
        if (grade >= 12) return "Assez Bien";
        if (grade >= 10) return "Passable";
        return "Échec";
    }

    private String generateReference(TranscriptPdfDto dto) {
        return "Transcript-" + dto.getLevel() + "-" + dto.getProgram().substring(0, 3) + "-"
                + dto.getAcademicYear().replace("/", "") + "-" + dto.getSemester() + "-" + dto.getStudentId();
    }

    public ByteArrayInputStream generateTranscriptsBatch(List<TranscriptPdfDto> dtoList) throws DocumentException {
        try (ByteArrayOutputStream zipOut = new ByteArrayOutputStream();
             ZipOutputStream zipOutputStream = new ZipOutputStream(zipOut)) {

            for (TranscriptPdfDto dto : dtoList) {
                ByteArrayInputStream pdfStream = generateTranscriptPdf(dto, null);
                ZipEntry zipEntry = new ZipEntry(generatePdfFileName(dto));
                zipOutputStream.putNextEntry(zipEntry);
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

    public ByteArrayInputStream generateTranscriptsBatch(List<TranscriptPdfDto> dtoList, Long universityId) throws DocumentException {
        try (ByteArrayOutputStream zipOut = new ByteArrayOutputStream();
             ZipOutputStream zipOutputStream = new ZipOutputStream(zipOut)) {

            for (TranscriptPdfDto dto : dtoList) {
                ByteArrayInputStream pdfStream = generateTranscriptPdf(dto, universityId); // <-- Passe l'ID ici
                ZipEntry zipEntry = new ZipEntry(generatePdfFileName(dto));
                zipOutputStream.putNextEntry(zipEntry);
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
        String nameClean = dto.getStudentName()
                .replaceAll("[^a-zA-Z0-9\\-_\\s]", "")
                .replaceAll("\\s+", "_");
        return String.format("Transcript_%s_%s_%s_%s.pdf",
                nameClean, dto.getStudentId(), dto.getLevel(), dto.getSemester());
    }

    public List<TranscriptPdfDto> getTranscriptsBySemester(String semester) {
        // Récupérer les transcripts réels via le service
        List<TranscriptDTO> transcripts = transcriptService.getTranscriptsFlexible(null, null, null);
        return transcripts.stream()
                .filter(dto -> semester.equals("all") || dto.getSemester().equalsIgnoreCase(semester))
                .map(dto -> TranscriptPdfDto.builder()
                        .studentName(dto.getName())
                        .studentId(dto.getRegisterNumber())
                        .program(dto.getMajor())
                        .level(dto.getLevel())
                        .academicYear(dto.getUniversityYear())
                        .semester(dto.getSemester())
                        .average(dto.getAverageGenerale() != null ? dto.getAverageGenerale() : 0.0)
                        .enrolledCredits(dto.getCreditsRegistered() != null ? dto.getCreditsRegistered() : 0)
                        .validatedCredits(dto.getCreditsValid() != null ? dto.getCreditsValid() : 0)
                        .totalValidatedCredits(dto.getTotalCreditsValid() != null ? dto.getTotalCreditsValid() : 0)
                        .cumulativeAverage(dto.getCumulativeAverage() != null ? dto.getCumulativeAverage() : 0.0)
                        .appreciation("") // À adapter si tu veux une appréciation personnalisée
                        .grades(dto.getGrades().stream().map(g -> new GradeDto(
                                g.getCode(),
                                g.getMajorName(),
                                g.getValue(),
                                g.getCredit()
                        )).collect(Collectors.toList()))
                        .build())
                .collect(Collectors.toList());
    }

    public List<TranscriptPdfDto> getTranscriptsByIds(List<Long> studentIds, List<Long> semesterIds, String universityYear) {
        if (studentIds == null || studentIds.isEmpty()) {
            studentIds = userRepository.findByRole(Role.STUDENT).stream().map(User::getId).collect(Collectors.toList());
        }
        if (semesterIds == null || semesterIds.isEmpty()) {
            semesterIds = semesterRepository.findAll().stream().map(Semester::getId).collect(Collectors.toList());
        }
        List<TranscriptDTO> transcripts = transcriptService.getTranscriptsFlexible(studentIds, semesterIds, universityYear);
        return transcripts.stream()
                .map(dto -> TranscriptPdfDto.builder()
                        .studentName(dto.getName())
                        .studentId(dto.getRegisterNumber())
                        .program(dto.getMajor())
                        .level(dto.getLevel())
                        .academicYear(dto.getUniversityYear())
                        .semester(dto.getSemester())
                        .average(dto.getAverageGenerale() != null ? dto.getAverageGenerale() : 0.0)
                        .enrolledCredits(dto.getCreditsRegistered() != null ? dto.getCreditsRegistered() : 0)
                        .validatedCredits(dto.getCreditsValid() != null ? dto.getCreditsValid() : 0)
                        .totalValidatedCredits(dto.getTotalCreditsValid() != null ? dto.getTotalCreditsValid() : 0)
                        .cumulativeAverage(dto.getCumulativeAverage() != null ? dto.getCumulativeAverage() : 0.0)
                        .appreciation("") // À adapter si tu veux une appréciation personnalisée
                        .grades(dto.getGrades().stream().map(g -> new GradeDto(
                                g.getCode(),
                                g.getMajorName(),
                                g.getValue(),
                                g.getCredit()
                        )).collect(Collectors.toList()))
                        .build())
                .collect(Collectors.toList());
    }

}
