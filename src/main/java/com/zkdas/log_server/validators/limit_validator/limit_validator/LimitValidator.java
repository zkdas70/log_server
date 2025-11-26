package com.zkdas.log_server.validators.limit_validator.limit_validator;


import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class LimitValidator implements ConstraintValidator<ValidLimit, Integer> {

    @Override
    public boolean isValid(Integer value, ConstraintValidatorContext context) {
        if (value == null) {
            return false;
        }

        return value < 1_000 && value > 10;
    }
}