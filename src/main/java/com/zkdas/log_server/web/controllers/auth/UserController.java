package com.zkdas.log_server.web.controllers.auth;

import com.zkdas.log_server.database.entity.user.CustomUserDetails;
import com.zkdas.log_server.database.entity.user.RawUserDtoMapper;
import com.zkdas.log_server.database.repository.UserRepository;
import com.zkdas.log_server.web.form.change_password_form.ChangePasswordForm;
import com.zkdas.log_server.web.form.change_password_form.ChangePasswordFormMapper;
import com.zkdas.log_server.web.form.user_edit_form.UserEditForm;
import com.zkdas.log_server.web.service.CustomUserDetailsService;
import jakarta.validation.Valid;
import org.apache.coyote.BadRequestException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.NoSuchElementException;

import com.zkdas.log_server.web.form.user_edit_form.UserEditFormMapper;


@Controller
@RequestMapping("/user/")
class UserController {
    private final UserRepository _USER_REPOSITORY;
    /**
     * Компонент для хеширования паролей
     */
    private final CustomUserDetailsService _USER_DETAILS_SERVICE;

    UserController(UserRepository userRepository, CustomUserDetailsService userDetailsService) {
        this._USER_REPOSITORY = userRepository;

        this._USER_DETAILS_SERVICE = userDetailsService;
    }

    @GetMapping("/profile")
    public String profile(Model model, @AuthenticationPrincipal CustomUserDetails user) {
        model.addAttribute("user_entity", user.user_entity());

        return "profile";
    }

    @GetMapping("/edit")
    public String edit_user_form(Model model, @AuthenticationPrincipal CustomUserDetails user) {
        model.addAttribute("user_edit_form",
                           UserEditFormMapper.to_dto(user.user_entity()));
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

        var entity = UserEditFormMapper.update_entity(form, this._USER_REPOSITORY.find_by_id(
                user.user_entity().id()).orElseThrow()
        );

        this._USER_REPOSITORY.update(
                entity.id(), entity.nickname(), entity.first_name(), entity.last_name(), entity.patronymic()
        );

        user.update_entity(entity);

        return "redirect:/";
    }

    @GetMapping("/change-password")
    public String change_password_form(Model model, @AuthenticationPrincipal CustomUserDetails user) {
        model.addAttribute("change_password_form", ChangePasswordFormMapper.to_form(user));

        return "forms/change_password_form";
    }

    @PostMapping("/change-password")
    public String change_password(@Valid @ModelAttribute("change_password_form") ChangePasswordForm form,
                                  BindingResult result,
                                  @AuthenticationPrincipal CustomUserDetails user,
                                  Model model) {

        if (!form.new_password().equals(form.confirm_password())) {
            model.addAttribute("new_password_error", "Пароли не совпадают");
            return "forms/change_password_form";
        }

        if (result.hasErrors()) {
            return "forms/change_password_form";
        }

        try {
            this._USER_DETAILS_SERVICE.update_user_password_or_nick(user.user_entity().id(), form.old_password(),RawUserDtoMapper.from_form(form));
        } catch (BadRequestException e) {
            model.addAttribute("old_password_error", "Неверный пароль");
            return "forms/change_password_form";
        }

        return "redirect:/user/profile";
    }

    @GetMapping("/load-avatar")
    public String load_avatar(Model model, @AuthenticationPrincipal CustomUserDetails user) {
        return "forms/load_avatar_form";
    }
}
