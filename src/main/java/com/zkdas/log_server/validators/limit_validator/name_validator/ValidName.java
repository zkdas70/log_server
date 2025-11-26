package com.zkdas.log_server.validators.limit_validator.name_validator;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = NameValidator.class)
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidName {
    String message() default "Имя должно содержать только буквы одного алфавита";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
