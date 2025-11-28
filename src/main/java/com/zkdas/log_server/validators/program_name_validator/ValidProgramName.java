package com.zkdas.log_server.validators.program_name_validator;

import com.zkdas.log_server.validators.name_validator.NameValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = ProgramNameValidator.class)
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidProgramName {
    String message() default "Имя программы должно содержать только буквы, цифры и символы (' ', '-', '_')";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
