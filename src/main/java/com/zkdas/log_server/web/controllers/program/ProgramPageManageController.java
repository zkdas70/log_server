package com.zkdas.log_server.web.controllers.program;

import com.zkdas.log_server.database.entity.ProgramEntity;
import com.zkdas.log_server.database.entity.user.CustomUserDetails;
import com.zkdas.log_server.web.form.AddProgramForm;
import com.zkdas.log_server.web.service.ProgramService;
import com.zkdas.log_server.web.service.TokenGenerator;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;


@Controller
@RequestMapping("/programs/")
public class ProgramPageManageController {
    private final TokenGenerator _TOKEN_GENERATOR;
    private final ProgramService _PROGRAM_SERVICE;

    public ProgramPageManageController(ProgramService program_service, TokenGenerator token_generator) {
        this._PROGRAM_SERVICE = program_service;
        this._TOKEN_GENERATOR = token_generator;
    }

    @GetMapping("/create")
    public String registration_form(Model model) {
        model.addAttribute("program_form", new AddProgramForm());
        return "forms/create_program_form";
    }

    @PostMapping("/create")
    public String create_program(@Valid @ModelAttribute("program_form") AddProgramForm form,
                                 BindingResult result,
                                 @AuthenticationPrincipal CustomUserDetails user,
                                 Model model,
                                 HttpServletRequest request) {

        if (result.hasErrors()) {
            model.addAttribute("program_form", form);
            return "forms/create_program_form";
        }

        var p = new ProgramEntity();
        p.name(form.program_name());
        p.author(user.user_entity());
        p.responsible(user.user_entity());
        p.hashToken(this._TOKEN_GENERATOR.generate_token());

        this._PROGRAM_SERVICE.create_program(p);
        return "redirect:/";
    }
}
