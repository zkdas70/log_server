package com.zkdas.log_server.web.controllers;

import com.zkdas.log_server.repository.LogRepository;
import com.zkdas.log_server.web.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class LogTableController {
    private final LogRepository _LOG_REPOSITORY;

    @Autowired
    public LogTableController(LogRepository logRepository) {
        this._LOG_REPOSITORY = logRepository;
    }


    @GetMapping("/logs/{program_id}/{start_table}/{limit}")
    public String logs_table(Model model,
                             @PathVariable int program_id,
                             @PathVariable long start_table,
                             @PathVariable long limit) {

        if (limit > 1_000 || limit < 10){
            throw new ResourceNotFoundException();
        }


        model.addAttribute("title", String.format("Логи"));

        model.addAttribute("logs", this._LOG_REPOSITORY.find_logs_by_program_id(program_id, start_table, limit));

        return "logs_table";
    }

}
