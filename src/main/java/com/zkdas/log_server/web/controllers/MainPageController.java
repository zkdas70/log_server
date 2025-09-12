package com.zkdas.log_server.web.controllers;

import org.springframework.ui.Model;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.text.Format;

@Controller
public class MainPageController {
    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("title", "Главная страница");

        return "index";
    }

    @GetMapping("/test/{name}")
    public String test(Model model, @PathVariable String name){
        model.addAttribute("title", String.format("Name: %s", name));

        return "index";
    }
}
