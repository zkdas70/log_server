package com.zkdas.log_server.web.controllers.admin;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;


@Controller
@RequestMapping("/admin")
public class AdminController {

    @GetMapping
    private String admin() {
        return "admin/admin_main";
    }

    @GetMapping("users")
    private String admin_users() {
        return "admin/admin_users";
    }

    @GetMapping("groups")
    private String admin_groups() {
        return "admin/admin_groups";
    }

    @GetMapping("programs")
    private String admin_programs() {
        return "admin/admin_programs";
    }

}
