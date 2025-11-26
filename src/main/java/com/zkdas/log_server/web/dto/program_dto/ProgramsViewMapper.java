package com.zkdas.log_server.web.dto.program_dto;

import com.zkdas.log_server.database.entity.ProgramsView;

// утилита для преобразования сущностей в DTO
public final class ProgramsViewMapper {

    // запрет на создание экземпляров
    private ProgramsViewMapper() {}

    // преобразование сущности в неизменяемый DTO
    public static ProgramsViewDto to_dto(ProgramsView entity) {
        return new ProgramsViewDto(
                entity.id(),
                entity.program_name(),
                entity.author_nickname(),
                entity.author_id(),
                entity.responsible_nickname(),
                entity.responsible_id()
        );
    }
}
