package com.zkdas.log_server.web.form;

import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;

public class ConfirmForm {
    @NotEmpty(message = "подтвердите операцию")
    @Getter
    private boolean is_confirm;

}
