package com._projects.grade.repository.core;

import com._projects.grade.model.core.Template;
import org.springframework.data.jpa.repository.JpaRepository;

//A modifier
public interface TemplateRepository extends JpaRepository<Template, Integer> {
}
