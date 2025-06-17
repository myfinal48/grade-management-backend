package com._projects.grade.utils;

import com._projects.grade.model.program.Semester;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.time.LocalDate;

public class StartDateAfterCreatedAtValidator implements ConstraintValidator<StartDateAfterCreatedAt, Semester> {
    
    @Override
    public boolean isValid(Semester semester, ConstraintValidatorContext context) {
        if (semester.getStartDate() == null || semester.getCreatedAt() == null) {
            return true;
        }
        return !semester.getStartDate().isBefore(semester.getCreatedAt());
    }
}