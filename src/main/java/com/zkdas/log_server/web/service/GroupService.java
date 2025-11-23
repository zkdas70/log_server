package com.zkdas.log_server.web.service;

import com.zkdas.log_server.database.entity.Program;
import com.zkdas.log_server.database.entity.permission.Group;
import com.zkdas.log_server.database.entity.permission.PermissionType;
import com.zkdas.log_server.database.entity.user.UnSafeUser;
import com.zkdas.log_server.database.repository.GroupRepository;
import com.zkdas.log_server.database.repository.PTGRepository;
import org.apache.catalina.User;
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

    /**
     * Создаёт группу с указанным уровнем прав для конкретной программы.
     * <p>
     * Алгоритм работы:
     * <ul>
     *     <li>формируется объект {@link Group} с текущей датой и временем создания;</li>
     *     <li>устанавливается тип прав {@link PermissionType};</li>
     *     <li>формируется имя группы в формате {@code <имя программы>_<тип прав>} (в нижнем регистре);</li>
     *     <li>сохраняется группа в базе данных через {@link GroupRepository};</li>
     *     <li>создаётся связь между программой и группой через {@link PTGRepository}.</li>
     * </ul>
     * <p>
     * После выполнения метод возвращает созданный объект {@link Group}.
     *
     * @param program_entity  сущность программы, для которой создаётся группа
     * @param permission_type тип прав доступа группы
     * @return созданная группа
     */
    public Group create_group(Program program_entity, PermissionType permission_type) {
        var group_entity = new Group();
        group_entity.created_at(OffsetDateTime.now());
        group_entity.permission_type(permission_type);
        group_entity.name(String.format("%s_%s", program_entity.name(), permission_type.toString().toLowerCase()));

        this._GROUP_REPOSITORY.save(group_entity);
        this._PTG_REPOSITORY.save(program_entity, group_entity);

        return group_entity;
    }

    @Transactional
    public void remove_user_from_group(long group_id, long user_id) {
        this._GROUP_REPOSITORY.remove_user_from_group(group_id, user_id);
    }

    public List<Group> get_user_groups(long user_id, int limit, long offset) {
        return this._GROUP_REPOSITORY.find_user_groups(user_id, limit, offset);
    }

    public List<UnSafeUser> get_all_group_users(long group_id, int limit, long offset) {
        return this._GROUP_REPOSITORY.find_group_users(group_id, limit, offset);
    }

    public Group get_by_id(Long group_id) throws NoSuchElementException {
        return this._GROUP_REPOSITORY.get_by_id(group_id).orElseThrow();
    }
}
