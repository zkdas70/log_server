package com.zkdas.log_server.web.controllers;

import com.zkdas.log_server.database.User;
import com.zkdas.log_server.form.RegistrationForm;
import com.zkdas.log_server.repository.UserRepository;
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

@Controller
public class RegistrationController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public RegistrationController(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("registrationForm", new RegistrationForm());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute RegistrationForm form,
                               BindingResult result,
                               Model model,
                               HttpServletRequest request) {
        if (result.hasErrors()) {
            return "register";
        }

        if (!form.getPassword().equals(form.getConfirmPassword())) {
            model.addAttribute("passwordError", "Пароли не совпадают");
            return "register";
        }

        if (userRepository.find_by_username(form.getUsername()).isPresent()) {
            model.addAttribute("usernameError", "Такой логин уже занят");
            return "register";
        }

        // создаём пользователя
        User newUser = new User();
        newUser.set_nick(form.getUsername());
        newUser.set_password_hash(passwordEncoder.encode(form.getPassword()));

        userRepository.save(newUser);


        try {
            request.login(form.getUsername(), form.getPassword());
        } catch (ServletException e) {
            throw new RuntimeException(e);
        }
        return "redirect:/";
    }
}