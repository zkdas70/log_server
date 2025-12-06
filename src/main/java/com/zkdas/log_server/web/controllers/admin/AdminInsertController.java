package com.zkdas.log_server.web.controllers.admin;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/insert/")
public class AdminInsertController {
    @GetMapping("user")
    private String admin_edit_user() {
        return "redirect:admin/";
    }

    @GetMapping("program")
    private String admin_edit_program() {
        return "redirect:admin/";
    }

    @GetMapping("group")
    private String admin_edit_group() {
        return "redirect:admin/";
    }
}
