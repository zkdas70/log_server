package com.zkdas.log_server.web.controllers;

import com.zkdas.log_server.form.LoginForm;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.User;
import org.springframework.ui.Model;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.text.Format;

@Controller
public class MainPageController {
    @GetMapping("/")
    public String index(Model model, @AuthenticationPrincipal User user) {
        String username;

        if (user != null) {
            username = user.getUsername();
        } else {
            username = "аноним";
        }

        model.addAttribute("title", "привет " + username);

        return "index";
    }

    @GetMapping("/test/{name}")
    public String test(Model model, @PathVariable String name){
        model.addAttribute("title", String.format("Name: %s", name));

        return "index";
    }

    @GetMapping("/login")
    public String loginForm(Model model) {
        model.addAttribute("loginForm", new LoginForm());
        return "login";
    }
}
