package com.zkdas.log_server.web.service;

import com.zkdas.log_server.database.entity.SafeProgram;
import com.zkdas.log_server.database.entity.group.PermissionType;
import com.zkdas.log_server.database.repository.GroupRepository;
import com.zkdas.log_server.database.repository.ProgramRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProgramService {
    private final ProgramRepository _PROGRAM_REPOSITORY;

    public ProgramService(ProgramRepository program_repository, GroupRepository groupRepository) {
        this._PROGRAM_REPOSITORY = program_repository;

    }

    @Transactional
    public void create_program(SafeProgram program_entity) {
        // TODO добавить валидацию от HSS
        this._PROGRAM_REPOSITORY.save(program_entity);

        var
    }

}
