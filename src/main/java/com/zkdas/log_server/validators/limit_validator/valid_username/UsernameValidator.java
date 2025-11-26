package com.zkdas.log_server.validators.limit_validator.valid_username;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class UsernameValidator implements ConstraintValidator<ValidUsername, String> {
    private static final String USERNAME_PATTERN = "^[a-zA-Z0-9]+$";

    @Override
    public boolean isValid(String username, ConstraintValidatorContext context) {
        if (username == null || username.isEmpty()) {
            return true; // пустые проверяются @NotEmpty отдельно
        }

        return username.matches(USERNAME_PATTERN);
    }
}
