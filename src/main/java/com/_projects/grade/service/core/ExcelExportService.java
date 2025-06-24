package com._projects.grade.service.core;

import java.io.IOException;
import java.util.List;

public interface ExcelExportService {
    /**
     * Génère un fichier Excel contenant le relevé de notes d'un étudiant
     *
     * @param studentIds     Le relevé de notes contenant les métadonnées
     * @param semesterIds
     * @param universityYear
     * @return Tableau d'octets représentant le fichier Excel
     * @throws IOException En cas d'erreur d'écriture du fichier
     */
    byte[] generateTranscriptsExcel(List<Long> studentIds, List<Long> semesterIds, String universityYear) throws IOException;
}
