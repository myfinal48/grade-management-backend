package com._projects.grade.service.core;

import com._projects.grade.model.core.EmailHistory;
import com._projects.grade.repository.core.EmailHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EmailHistoryServiceImpl implements EmailHistoryService {
    private final EmailHistoryRepository repository;

    @Override
    public EmailHistory saveHistory(EmailHistory history) {
        return repository.save(history);
    }

    @Override
    public List<EmailHistory> getAllHistory() {
        return repository.findAll();
    }

    @Override
    public void deleteHistory(Long id) {
        repository.deleteById(id);
    }

    @Override
    public EmailHistory updateHistory(Long id, EmailHistory updated) {
        return repository.findById(id)
            .map(existing -> {
                existing.setRecipient(updated.getRecipient());
                existing.setSubject(updated.getSubject());
                existing.setBody(updated.getBody());
                existing.setSentAt(updated.getSentAt());
                existing.setSuccess(updated.isSuccess());
                existing.setErrorMessage(updated.getErrorMessage());
                return repository.save(existing);
            })
            .orElseThrow(() -> new RuntimeException("EmailHistory not found"));
    }
} 