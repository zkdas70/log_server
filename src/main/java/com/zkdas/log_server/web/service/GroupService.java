package com.zkdas.log_server.web.service;

import com.zkdas.log_server.database.entity.Program;
import com.zkdas.log_server.database.entity.Group;
import com.zkdas.log_server.database.entity.ProgramsView;
import com.zkdas.log_server.database.entity.UserGroupsAccess;
import com.zkdas.log_server.database.entity.permission.PermissionType;
import com.zkdas.log_server.database.entity.user.UnSafeUser;
import com.zkdas.log_server.database.repository.GroupRepository;
import com.zkdas.log_server.database.repository.PTGRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Сервис для управления группами доступа программ.
 * <p>
 * Отвечает за создание групп с различными уровнями прав
 * и формирование связей между программами и группами.
 */
@Service
public class GroupService {
    private final GroupRepository _GROUP_REPOSITORY;
    private final PTGRepository _PTG_REPOSITORY;

    public GroupService(GroupRepository _GROUP_REPOSITORY, PTGRepository ptgRepository) {
        this._GROUP_REPOSITORY = _GROUP_REPOSITORY;
        this._PTG_REPOSITORY = ptgRepository;
    }


    public Group create_group(Program program_entity) {
        var group_entity = new Group();
        group_entity.created_at(OffsetDateTime.now());
        group_entity.name(String.format("%s_group", program_entity.name()));

        this._GROUP_REPOSITORY.save(group_entity);
        this._PTG_REPOSITORY.save(program_entity, group_entity);

        return group_entity;
    }

    @Transactional
    public void remove_user_from_group(long group_id, long user_id) {
        this._GROUP_REPOSITORY.remove_user_from_group(group_id, user_id);
    }

    public List<UserGroupsAccess> get_user_groups(long user_id, int limit, long offset) {
        return this._GROUP_REPOSITORY.find_user_groups(user_id, limit, offset);
    }

    public List<UnSafeUser> get_all_group_users(long group_id, int limit, long offset) {
        return this._GROUP_REPOSITORY.find_group_users(group_id, limit, offset);
    }

    public List<ProgramsView> get_all_group_programs(long group_id, int limit, long offset) {
        return this._GROUP_REPOSITORY.get_all_group_programs(group_id, limit, offset);
    }

    public Group get_by_id(Long group_id) throws NoSuchElementException {
        return this._GROUP_REPOSITORY.get_by_id(group_id).orElseThrow();
    }
}
