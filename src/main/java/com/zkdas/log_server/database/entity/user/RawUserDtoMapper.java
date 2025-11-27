package com.zkdas.log_server.database.entity.user;

import com.zkdas.log_server.web.form.RegistrationForm;
import com.zkdas.log_server.web.form.change_password_form.ChangePasswordForm;

public final class RawUserDtoMapper {
    // запрет на создание экземпляров
    private RawUserDtoMapper() {}

    static public RawUserDto from_form(ChangePasswordForm form) {
        return new RawUserDto(form.username(), form.new_password(), null, null, null);
    }

    static public RawUserDto from_form(RegistrationForm form) {
        return new RawUserDto(form.username(), form.password(), null, null, null);
    }
}
