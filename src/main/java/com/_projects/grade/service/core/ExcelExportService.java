package com._projects.grade.service.core;

import java.util.List;

public interface ExcelExportService {

    byte[] generateTranscriptsExcel(List<Long> studentIds, List<Long> semesterIds, String universityYear);
}
