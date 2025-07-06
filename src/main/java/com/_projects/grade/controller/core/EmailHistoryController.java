package com._projects.grade.controller.core;

import com._projects.grade.model.core.EmailHistory;
import com._projects.grade.service.core.EmailHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("${api.prefix}/emails/history")
@RequiredArgsConstructor
public class EmailHistoryController {
    private final EmailHistoryService emailHistoryService;

    @GetMapping
    public List<EmailHistory> getAllHistory() {
        return emailHistoryService.getAllHistory();
    }

    @DeleteMapping("/{id}")
    public void deleteHistory(@PathVariable Long id) {
        emailHistoryService.deleteHistory(id);
    }

    @PutMapping("/{id}")
    public EmailHistory updateHistory(@PathVariable Long id, @RequestBody EmailHistory updated) {
        return emailHistoryService.updateHistory(id, updated);
    }
} 