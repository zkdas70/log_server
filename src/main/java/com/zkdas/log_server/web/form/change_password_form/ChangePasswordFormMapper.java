package com.zkdas.log_server.web.form.change_password_form;

import com.zkdas.log_server.database.entity.user.CustomUserDetails;
import com.zkdas.log_server.database.entity.user.UnSafeUser;

public final class ChangePasswordFormMapper {
    private ChangePasswordFormMapper() {}

    public static ChangePasswordForm to_form(CustomUserDetails user) {
        return to_form(user.user_entity());
    }

    public static ChangePasswordForm to_form(UnSafeUser user) {
        var form = new ChangePasswordForm();

        form.username(user.nickname());

        return form;
    }
}
