package com.zkdas.log_server.web.form;

import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

public class AddProgramForm {
    @NotEmpty(message = "Введите имя программы")
    @Getter
    @Setter
    private String program_name;
}
