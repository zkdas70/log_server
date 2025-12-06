package com.zkdas.log_server.web.form;

import com.zkdas.log_server.validators.program_name_validator.ValidProgramName;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.validator.constraints.Length;

public class AddProgramForm {
    @NotEmpty(message = "Введите имя программы")
    @Getter
    @Setter
    @ValidProgramName
    @Length(min = 5, max = 255)
    private String program_name;
}
