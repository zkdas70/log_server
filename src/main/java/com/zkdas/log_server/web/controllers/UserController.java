package com.zkdas.log_server.web.controllers;

import com.zkdas.log_server.database.entity.user.CustomUserDetails;
import com.zkdas.log_server.database.repository.UserRepository;
import com.zkdas.log_server.web.form.user_edit_form.UserEditForm;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.NoSuchElementException;

import static com.zkdas.log_server.web.form.user_edit_form.UserEditFormMapper.to_dto;
import static com.zkdas.log_server.web.form.user_edit_form.UserEditFormMapper.update_entity;

@Controller
@RequestMapping("/user/")
class UserController {
    private final UserRepository _USER_REPOSITORY;

    UserController(UserRepository userRepository) {
        this._USER_REPOSITORY = userRepository;
    }

    @GetMapping("/edit")
    public String edit_user_form(Model model, @AuthenticationPrincipal CustomUserDetails user) {
        model.addAttribute("user_edit_form",
                           to_dto(this._USER_REPOSITORY.find_by_id(user.user_entity().id()).orElseThrow()));
        return "forms/edit_form";
    }

    @PostMapping("/edit")
    public String edit_user(@Valid @ModelAttribute("user_edit_form") UserEditForm form,
                            BindingResult result,
                            @AuthenticationPrincipal CustomUserDetails user,
                            Model model) {

        // если ник был сменен
        if (!form.username().equals(user.user_entity().nickname())) {
            try { // если ник свободен выйдет из try
                this._USER_REPOSITORY.find_by_username(form.username()).orElseThrow();

                model.addAttribute("user_edit_form", form);
                model.addAttribute("username_error", "Такой логин уже занят");
                return "forms/edit_form";
            } catch (NoSuchElementException ignored) {

            }
        }

        if (result.hasErrors()) {
            model.addAttribute("user_edit_form", form);
            return "forms/edit_form";
        }

        var entity = update_entity(form, this._USER_REPOSITORY.find_by_id(user.user_entity().id()).orElseThrow());
        this._USER_REPOSITORY.update(
                entity.id(), entity.nickname(), entity.first_name(), entity.last_name(), entity.patronymic()
        );
        user.update_entity(entity);

        return "redirect:/";
    }
}
