package com.zkdas.log_server.web.controllers;

import com.zkdas.log_server.database.entity.user.CustomUserDetails;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalModelAttribute {

    @ModelAttribute("current_avatar")
    public String current_avatar(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails u) {
            String path = u.user_entity().avatar_path();
            return path != null ? "/api/avatar/" + path : "/img/ava.png";
        }
        return "/img/ava.png";
    }
}
