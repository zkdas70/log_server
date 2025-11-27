package com.zkdas.log_server.web.service;

import com.zkdas.log_server.database.entity.GroupEntity;
import com.zkdas.log_server.database.entity.ProgramEntity;
import com.zkdas.log_server.database.entity.ProgramsViewDto;
import com.zkdas.log_server.database.entity.UserGroupAccessDto;
import com.zkdas.log_server.database.entity.user.UserEntity;
import com.zkdas.log_server.database.repository.GroupRepository;
import com.zkdas.log_server.database.repository.PTGRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.NoSuchElementException;

import static com.zkdas.log_server.database.utils.MaskTransformer.convert_to_SQL_mask;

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


    public GroupEntity create_group(ProgramEntity program_entity) {
        var group_entity = new GroupEntity();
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

    public List<UserGroupAccessDto> get_user_groups(long user_id, int limit, long offset) {
        return this._GROUP_REPOSITORY.find_user_groups(user_id, limit, offset);
    }

    public List<UserEntity> get_all_group_users(long group_id, int limit, long offset) {
        return this._GROUP_REPOSITORY.find_group_users(group_id, limit, offset);
    }

    public List<ProgramsViewDto> get_all_group_programs(long group_id, int limit, long offset) {
        return this._GROUP_REPOSITORY.get_all_group_programs(group_id, limit, offset);
    }

    public List<ProgramsViewDto> find_by_name_mask_group_programs(long group_id, String mask, int limit, long offset) {
        return this._GROUP_REPOSITORY.find_by_name_mask_group_programs(group_id,
                                                                       convert_to_SQL_mask(mask),
                                                                       limit, offset);
    }

    public GroupEntity get_by_id(Long group_id) throws NoSuchElementException {
        return this._GROUP_REPOSITORY.get_by_id(group_id).orElseThrow();
    }
}
