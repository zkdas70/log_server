package com.zkdas.log_server.web.form.user_edit_form;

import com.zkdas.log_server.database.entity.ProgramsView;
import com.zkdas.log_server.database.entity.user.UnSafeUser;
import com.zkdas.log_server.web.dto.program_dto.ProgramsViewDto;

import java.util.Objects;

public final class UserEditFormMapper {

    // запрет на создание экземпляров
    private UserEditFormMapper() {}

    // преобразование сущности в неизменяемый DTO
    public static UserEditForm to_dto(UnSafeUser entity) {
        return new UserEditForm(
                entity.nickname(),
                entity.first_name(),
                entity.last_name(),
                entity.patronymic()
        );
    }

    public static UnSafeUser update_entity(UserEditForm dto, UnSafeUser entity) {
        entity.nickname(dto.username());
        entity.first_name(Objects.equals(dto.firstname(), "") ? dto.firstname() : null);
        entity.last_name(Objects.equals(dto.lastname(), "") ? dto.lastname() : null);
        entity.patronymic(Objects.equals(dto.patronymic(), "") ? dto.patronymic() : null);

        return entity;
    }
}