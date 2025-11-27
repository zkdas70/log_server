package com.zkdas.log_server.web.controllers.auth;

import com.zkdas.log_server.database.entity.user.UnSafeUser;
import com.zkdas.log_server.web.form.RegistrationForm;
import com.zkdas.log_server.database.repository.UserRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * Контроллер для обработки регистрации пользователей.
 * <p>
 * Предоставляет методы для отображения формы регистрации и
 * обработки отправки данных формы.
 */
@Controller
public class RegistrationController {
    /**
     * Репозиторий для работы с пользователями
     */
    private final UserRepository _USER_REPOSITORY;
    /**
     * Компонент для хеширования паролей
     */
    private final PasswordEncoder _PASSWORD_ENCODER;

    /**
     * Конструктор контроллера регистрации.
     *
     * @param userRepository  репозиторий для работы с пользователями
     * @param passwordEncoder компонент для хеширования паролей
     */
    public RegistrationController(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this._USER_REPOSITORY = userRepository;
        this._PASSWORD_ENCODER = passwordEncoder;
    }

    /**
     * Отображает форму регистрации пользователю.
     */
    @GetMapping("/register")
    public String registration_form(Model model) {
        model.addAttribute("registration_form", new RegistrationForm());
        return "forms/register_form";
    }

    /**
     * Обрабатывает POST-запрос на регистрацию нового пользователя.
     * <p>
     * Проверяет корректность введенных данных, совпадение паролей и уникальность логина.
     * При успешной регистрации создает нового пользователя, сохраняет его в репозитории
     * и автоматически выполняет вход в систему.
     *
     * @param form    объект формы регистрации, заполненный пользователем
     * @param result  результат валидации формы
     * @param model   модель для передачи данных в представление
     * @param request HTTP-запрос, необходимый для выполнения автоматического логина
     * @throws RuntimeException если не удалось выполнить автоматический вход
     */
    @PostMapping("/register")
    public String register_user(@Valid @ModelAttribute("registration_form") RegistrationForm form,
                                BindingResult result,
                                Model model,
                                HttpServletRequest request) {
        if (!form.password().equals(form.confirm_password())) {
            model.addAttribute("password_error", "Пароли не совпадают");
            return "forms/register_form";
        }

        if (this._USER_REPOSITORY.find_by_username(form.username()).isPresent()) {
            model.addAttribute("username_error", "Такой логин уже занят");
            return "forms/register_form";
        }

        if (result.hasErrors()) {
            return "forms/register_form";
        }


        // создание пользователя
        UnSafeUser new_user = new UnSafeUser();
        new_user.nickname(form.username());
        new_user.password_hash(this._PASSWORD_ENCODER.encode(form.password()));

        this._USER_REPOSITORY.save(new_user);


        try {
            request.login(form.username(), form.password());
        } catch (ServletException e) {
            throw new RuntimeException(e);
        }
        return "redirect:/";
    }
}