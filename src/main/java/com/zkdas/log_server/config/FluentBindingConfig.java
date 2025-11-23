package com.zkdas.log_server.config;

import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ControllerAdvice;

@ControllerAdvice
public class FluentBindingConfig {

    @InitBinder
    public void init_binder(WebDataBinder binder) {
        binder.initDirectFieldAccess();
    }
}
