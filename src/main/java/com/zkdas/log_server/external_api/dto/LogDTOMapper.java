package com.zkdas.log_server.external_api.dto;

import com.zkdas.log_server.database.entity.LogEntity;

public final class LogDTOMapper {
    private LogDTOMapper() {}

    public static LogDTO to_log_dto(LogEntity log_entity) {
        return new  LogDTO(log_entity.timestamp().toZonedDateTime(), log_entity.loggerName(),
                log_entity.level(),
                log_entity.message(), log_entity.jsonParams(), log_entity.traceback(),
                log_entity.filename(), log_entity.lineNumber(), log_entity.methodName());
    }
}
