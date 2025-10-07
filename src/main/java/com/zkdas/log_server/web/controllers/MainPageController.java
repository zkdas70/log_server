package com.zkdas.log_server.web.controllers;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.zkdas.log_server.database.User;

@Controller
public class MainPageController {
    @GetMapping("/")
    public String index(Model model, @AuthenticationPrincipal User user) {
        return "index";
    }

    @GetMapping("/test/{name}")
    public String test(Model model, @PathVariable String name) {
        model.addAttribute("title", String.format("Name: %s", name));

        return "index";
    }
}

