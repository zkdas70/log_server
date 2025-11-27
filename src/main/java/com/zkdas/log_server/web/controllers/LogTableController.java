package com.zkdas.log_server.web.controllers;

import com.zkdas.log_server.database.entity.ProgramEntity;
import com.zkdas.log_server.database.repository.LogRepository;
import com.zkdas.log_server.database.repository.ProgramRepository;
import com.zkdas.log_server.validators.limit_validator.limit_validator.ValidLimit;
import com.zkdas.log_server.web.exception.ResourceNotFoundException;
import jakarta.validation.constraints.Min;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Validated
@Controller
public class LogTableController {
    private final LogRepository _LOG_REPOSITORY;
    private final ProgramRepository _PROGRAM_REPOSITORY;

    @Autowired
    public LogTableController(LogRepository log_repository, ProgramRepository program_repository) {
        this._LOG_REPOSITORY = log_repository;
        this._PROGRAM_REPOSITORY = program_repository;
    }


    @GetMapping("/logs/{program_id}/{start_table}/{limit}")
    public String logs_table(Model model,
                             @PathVariable int program_id,
                             @Min(0) @PathVariable long start_table,
                             @ValidLimit @PathVariable int limit) {

        ProgramEntity program_entity = this._PROGRAM_REPOSITORY.find_program_by_id(program_id).orElseThrow(ResourceNotFoundException::new);

        model.addAttribute("title", String.format("Логи '%s'", program_entity.name()));

        model.addAttribute("logs", this._LOG_REPOSITORY.find_logs_by_program_id(program_id, start_table, limit));

        return "logs_table";
    }

}
