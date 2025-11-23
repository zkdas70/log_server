package com.zkdas.log_server.web.service;

import com.zkdas.log_server.database.entity.Program;
import com.zkdas.log_server.database.entity.permission.Group;
import com.zkdas.log_server.database.entity.permission.PermissionType;
import com.zkdas.log_server.database.repository.GroupRepository;
import com.zkdas.log_server.database.repository.PTGRepository;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;

@Service
public class GroupService {
    private final GroupRepository _GROUP_REPOSITORY;
    private final PTGRepository _PTG_REPOSITORY;

    public GroupService(GroupRepository _GROUP_REPOSITORY, PTGRepository ptgRepository) {
        this._GROUP_REPOSITORY = _GROUP_REPOSITORY;
        this._PTG_REPOSITORY = ptgRepository;
    }

    public Group create_group(Program program_entity, PermissionType permission_type) {
        var group_entity = new Group();
        group_entity.created_at(OffsetDateTime.now());
        group_entity.permission_type(permission_type);
        group_entity.name(String.format("%s_%s", program_entity.name(), permission_type.toString().toLowerCase()));

        this._GROUP_REPOSITORY.save(group_entity);
        this._PTG_REPOSITORY.save(program_entity, group_entity);

        return group_entity;
    }
}
