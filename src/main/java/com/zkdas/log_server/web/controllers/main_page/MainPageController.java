package com.zkdas.log_server.web.controllers.main_page;

import com.zkdas.log_server.database.user.CustomUserDetails;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;



@Controller
public class MainPageController {
    @GetMapping("/")
    public String index(Model model, @AuthenticationPrincipal CustomUserDetails user) {

        return "index";
    }

    @GetMapping("admin/test/")
    public String test(Model model) {
        return "index";
    }
}

