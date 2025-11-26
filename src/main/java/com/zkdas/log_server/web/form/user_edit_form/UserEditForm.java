package com.zkdas.log_server.web.form.user_edit_form;

import com.zkdas.log_server.validators.limit_validator.name_validator.ValidName;
import com.zkdas.log_server.validators.limit_validator.valid_username.ValidUsername;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class UserEditForm {
    @NotEmpty(message = "Введите логин")
    @ValidUsername
    private String username;

    @ValidName
    private String firstname;

    @ValidName
    private String lastname;

    @ValidName
    private String patronymic;
}
