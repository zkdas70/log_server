package com.zkdas.log_server.validators.limit_validator.limit_validator;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = LimitValidator.class) // Указываем класс, который выполнит проверку
@Target({ElementType.PARAMETER, ElementType.FIELD}) // Где может использоваться (параметры метода или поля)
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidLimit {

    // Стандартные параметры аннотации валидации
    String message() default "Limit value must be between 1 and 100"; // Сообщение об ошибке

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}