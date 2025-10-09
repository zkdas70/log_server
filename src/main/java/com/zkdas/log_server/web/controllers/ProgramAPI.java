package com.zkdas.log_server.web.controllers;

import com.zkdas.log_server.database.ProgramsView;
import com.zkdas.log_server.database.User;
import com.zkdas.log_server.dto.LimitOffsetDTO;
import com.zkdas.log_server.repository.ProgramRepository;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/view/programs")
public class ProgramAPI {
    private final ProgramRepository _PROGRAM_REPOSITORY;

    public ProgramAPI(ProgramRepository program_repository) {
        this._PROGRAM_REPOSITORY = program_repository;
    }

    @PostMapping("/get_programs")
    public List<ProgramsView> get_programs(
            @AuthenticationPrincipal User user,
            @RequestBody LimitOffsetDTO limit_offset
    ) {
        return this._PROGRAM_REPOSITORY.find_all_available_user_programs(user.get_id(), limit_offset.get_limit(), limit_offset.get_offset());
    }
}
