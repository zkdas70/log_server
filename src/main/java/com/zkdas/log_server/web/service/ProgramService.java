package com.zkdas.log_server.web.service;

import com.zkdas.log_server.database.entity.Program;
import com.zkdas.log_server.database.entity.permission.PermissionType;
import com.zkdas.log_server.database.repository.ProgramRepository;
import com.zkdas.log_server.database.repository.UTGRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Сервис для управления программами и связанными сущностями.
 * <p>
 * Отвечает за создание программ, формирование базовых групп доступа
 * и установку связей между автором и программой. Использует транзакции
 * для обеспечения целостности данных при создании новой программы.
 */
@Service
public class ProgramService {
    private final ProgramRepository _PROGRAM_REPOSITORY;
    private final GroupService _GROUP_SERVICE;
    private final UTGRepository _UTG_REPOSITORY;

    public ProgramService(ProgramRepository program_repository, GroupService groupService, UTGRepository utg_repository) {
        this._PROGRAM_REPOSITORY = program_repository;
        this._GROUP_SERVICE = groupService;
        this._UTG_REPOSITORY = utg_repository;
    }

    /**
     * Создаёт новую программу и формирует набор базовых групп доступа.
     * <p>
     * Алгоритм работы:
     * <ul>
     *     <li>сохраняется сущность программы;</li>
     *     <li>создаётся группа с уровнем прав администратора;</li>
     *     <li>создаются группы с правами записи и чтения;</li>
     *     <li>устанавливается связь между автором и административной группой.</li>
     * </ul>
     * <p>
     * Метод выполняется в транзакции. В случае возникновения исключения
     * вся последовательность операций будет откатана.
     *
     * @param program_entity сущность программы для сохранения
     */
    @Transactional
    public void create_program(Program program_entity) {
        // TODO добавить валидацию от HSS
        this._PROGRAM_REPOSITORY.save(program_entity);

        var admin = this._GROUP_SERVICE.create_group(program_entity, PermissionType.ADMIN);

        this._GROUP_SERVICE.create_group(program_entity, PermissionType.WRITE);
        this._GROUP_SERVICE.create_group(program_entity, PermissionType.READ);

        this._UTG_REPOSITORY.save(program_entity.author(), admin);
    }

}
