package com._projects.grade.service.core;

import com._projects.grade.model.core.EmailHistory;
import java.util.List;

public interface EmailHistoryService {
    EmailHistory saveHistory(EmailHistory history);
    List<EmailHistory> getAllHistory();
    void deleteHistory(Long id);
    EmailHistory updateHistory(Long id, EmailHistory updated);
} 