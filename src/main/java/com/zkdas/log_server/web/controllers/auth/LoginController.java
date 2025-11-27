package com.zkdas.log_server.web.controllers.auth;

import com.zkdas.log_server.web.form.LoginForm;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Контроллер для обработки авторизации пользователей.
 * <p>
 * Предоставляет метод для отображения формы входа в систему.
 */
@Controller
public class LoginController {
    /**
     * Отображает форму входа пользователю.
     */
    @GetMapping("/login")
    public String login_form(Model model) {
        model.addAttribute("login_form", new LoginForm());
        return "forms/login_form";
    }
}
