package com.zkdas.log_server.web.dto.program_dto;

import lombok.Value;
import lombok.experimental.Accessors;

/**
 * @param id                   идентификатор программы
 * @param program_name         название программы
 * @param author_nickname      никнейм автора
 * @param author_id            идентификатор автора
 * @param responsible_nickname никнейм ответственного
 * @param responsible_id       идентификатор ответственного
 */ // неизменяемый DTO для программы
@Accessors(fluent = true)
public record ProgramsViewDto(Integer id, String program_name, String author_nickname, Integer author_id,
                              String responsible_nickname, Integer responsible_id) {

}
