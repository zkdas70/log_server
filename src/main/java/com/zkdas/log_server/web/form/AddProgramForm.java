package com.zkdas.log_server.web.form;

import com.zkdas.log_server.validators.program_name_validator.ValidProgramName;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

public class AddProgramForm {
    @NotEmpty(message = "Введите имя программы")
    @Getter
    @Setter
    @ValidProgramName
    private String program_name;
}
