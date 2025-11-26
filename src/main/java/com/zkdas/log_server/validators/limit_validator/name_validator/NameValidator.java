package com.zkdas.log_server.validators.limit_validator.name_validator;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class NameValidator implements ConstraintValidator<ValidName, String> {

    @Override
    public boolean isValid(String name, ConstraintValidatorContext context) {
        if (name == null || name.isEmpty()) {
            return true; // пустые проверяются отдельно, если нужно
        }

        // первый символ определяет алфавит
        char first_char = name.charAt(0);
        boolean is_cyrillic = Character.UnicodeBlock.of(first_char) == Character.UnicodeBlock.CYRILLIC;
        boolean is_latin = Character.UnicodeBlock.of(first_char) == Character.UnicodeBlock.BASIC_LATIN;

        for (char c : name.toCharArray()) {
            if (!Character.isLetter(c)) {
                return false;
            }
            if (is_cyrillic && Character.UnicodeBlock.of(c) != Character.UnicodeBlock.CYRILLIC) {
                return false;
            }
            if (is_latin && Character.UnicodeBlock.of(c) != Character.UnicodeBlock.BASIC_LATIN) {
                return false;
            }
        }
        return true;
    }
}
