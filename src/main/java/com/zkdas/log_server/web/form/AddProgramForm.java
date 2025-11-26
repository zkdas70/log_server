package com.zkdas.log_server.web.form;

import com.zkdas.log_server.validators.limit_validator.valid_username.ValidUsername;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

public class AddProgramForm {
    @NotEmpty(message = "Введите имя программы")
    @Getter
    @Setter
    @ValidUsername // не совсем имя, но паттерн подходит
    private String program_name;
}
