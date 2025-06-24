package com._projects.grade.controller.core;

import org.springframework.web.bind.annotation.*;
import com._projects.grade.model.core.Template;
import com._projects.grade.service.core.TemplateService;
import lombok.RequiredArgsConstructor;
import java.util.List;

@RequestMapping("${api.prefix}/templates") // Chemin de base pour toutes les méthodes
@RestController
@RequiredArgsConstructor
public class TemplateController {
    private final TemplateService templateService;

    @GetMapping // GET /templates
    public List<Template> getTemplates() {
        return templateService.getTemplates();
    }

    @GetMapping("/{id}") // GET /templates/{id}
    public String getTemplateById(@PathVariable Long id) {
        return "Template avec ID : " + id;
    }

    @PostMapping // POST /templates
    public String createTemplate() {
        return "Template créé";
    }

    @PutMapping("/{id}") // PUT /templates/{id}
    public String updateTemplate(@PathVariable Long id) {
        return "Template mis à jour : " + id;
    }

    @DeleteMapping("/{id}") // DELETE /templates/{id}
    public String deleteTemplate(@PathVariable Long id) {
        return "Template supprimé : " + id;
    }
}
