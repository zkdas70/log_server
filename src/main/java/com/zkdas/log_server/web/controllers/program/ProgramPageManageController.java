package com.zkdas.log_server.web.controllers.program;

import com.zkdas.log_server.web.form.AddProgramForm;
import com.zkdas.log_server.web.service.ProgramService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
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
    private final ProgramService _PROGRAM_SERVICE;

    public ProgramPageManageController(ProgramService program_service) {
        this._PROGRAM_SERVICE = program_service;
    }

    @GetMapping("/create")
    public String registration_form(Model model) {
        model.addAttribute("program_form", new AddProgramForm());
        return "create_program";
    }

    @PostMapping("/create")
    public String create_program(@Valid @ModelAttribute("program_form") AddProgramForm form,
                                 BindingResult result,
                                 Model model,
                                 HttpServletRequest request) {


        return "redirect:/";
    }
}
