package com.zkdas.log_server.validators.program_name_validator;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class ProgramNameValidator implements ConstraintValidator<ValidProgramName, String> {
    private static final String NAME_PATTERN = "^[a-zA-Z0-9а-яА-Я \\-_]+$";

    @Override
    public boolean isValid(String username, ConstraintValidatorContext context) {
        if (username == null || username.isEmpty()) {
            return true; // пустые проверяются @NotEmpty отдельно
        }

        return username.matches(NAME_PATTERN);
    }
}
