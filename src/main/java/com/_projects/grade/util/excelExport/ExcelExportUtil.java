package com._projects.grade.util.excelExport;

import java.io.IOException;

public interface ExcelExportUtil {
    /**
     * Génère un fichier Excel contenant le relevé de notes d'un étudiant
     *
     * @param transcriptId Le relevé de notes contenant les métadonnées
     * @return Tableau d'octets représentant le fichier Excel
     * @throws IOException En cas d'erreur d'écriture du fichier
     */
    byte[] generateExcelTranscript(Long transcriptId) throws IOException;
}
