package com.zkdas.log_server.web.form.change_password_form;

import com.zkdas.log_server.web.form.BaseAuthenticationForm;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChangePasswordForm extends BaseAuthenticationForm {
    @NotEmpty()
    private String username;

    @NotEmpty(message = "Новый пароль обязателен")
    @Size(min = 10, message = "Пароль должен быть не меньше 10 символов")
    private String new_password;

    @NotEmpty(message = "Повторите пароль")
    private String confirm_password;

}
