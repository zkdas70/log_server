package com.zkdas.log_server.web.controllers;

import com.zkdas.log_server.database.ProgramsView;
import com.zkdas.log_server.repository.ProgramRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController()
public class ProgramAPI {
    private final ProgramRepository _PROGRAM_REPOSITORY;

    public ProgramAPI(ProgramRepository program_repository) {
        this._PROGRAM_REPOSITORY = program_repository;
    }

    @GetMapping("/api/programs/get_programs")
    public List<ProgramsView> get_programs(
            @RequestParam("limit") Integer limit,
            @RequestParam("offset") Integer offset
    ) {
        return this._PROGRAM_REPOSITORY.find_all(limit, offset);
    }
}
