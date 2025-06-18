package com._projects.grade.utils;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = StartDateAfterCreatedAtValidator.class)
public @interface StartDateAfterCreatedAt {
    String message() default "Start date must not be before creation date";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}