package com._projects.noname.repository.core;

import com._projects.noname.model.core.Template;
import org.springframework.data.jpa.repository.JpaRepository;

//A modifier
public interface TemplateRepository extends JpaRepository<Template, Integer> {
}
