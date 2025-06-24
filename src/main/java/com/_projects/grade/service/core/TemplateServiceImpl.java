package com._projects.grade.service.core;

import com._projects.grade.dto.core.TemplateDTO;
import com._projects.grade.model.core.Template;
import com._projects.grade.repository.core.TemplateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@RequiredArgsConstructor
@Service
public class TemplateServiceImpl implements TemplateService {

    private final TemplateRepository templateRepository;

    @Override
    public Template createTemplate(TemplateDTO dto) {
        return null;
    }

    @Override
    public Template updateTemplate(TemplateDTO dto) {
        return null;
    }

    @Override
    public Template getTemplateById(Long id) {
        return null;
    }

    @Override
    public List<Template> getTemplates() {
        return templateRepository.findAll();
    }

    @Override
    public void deleteTemplate(Long id) {

    }
}
