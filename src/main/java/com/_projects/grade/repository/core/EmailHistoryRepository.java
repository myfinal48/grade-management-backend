package com._projects.grade.repository.core;

import com._projects.grade.model.core.EmailHistory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmailHistoryRepository extends JpaRepository<EmailHistory, Long> {
} 