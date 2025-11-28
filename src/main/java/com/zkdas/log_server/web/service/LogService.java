package com.zkdas.log_server.web.service;

import com.zkdas.log_server.database.repository.LogRepository;
import com.zkdas.log_server.external_api.dto.LogDTO;
import com.zkdas.log_server.external_api.dto.LogDTOMapper;
import lombok.NonNull;
import org.springframework.stereotype.Service;

import java.util.List;

import static com.zkdas.log_server.database.utils.MaskTransformer.convert_to_SQL_mask;

@Service
public class LogService {
    private final LogRepository LOG_REPOSITORY;


    public LogService(LogRepository logRepository) {
        this.LOG_REPOSITORY = logRepository;
    }

    public List<LogDTO> find_logs_by_program_id(long program_id, long offset, long limit) {
        return this.LOG_REPOSITORY.find_logs_by_program_id(program_id, offset, limit)
                .stream().map(LogDTOMapper::to_log_dto).toList();
    }

    public List<LogDTO> find_logs_by_logger_mask(long program_id, @NonNull String mask, long offset, long limit) {
        return this.LOG_REPOSITORY.find_logs_by_program_id_and_logger_mask(program_id, convert_to_SQL_mask(mask),
                        offset, limit)
                .stream().map(LogDTOMapper::to_log_dto).toList();
    }

    public List<LogDTO> find_logs_by_message_mask(long program_id, @NonNull String mask, long offset, long limit) {
        return this.LOG_REPOSITORY.find_logs_by_program_id_and_message_mask(program_id, convert_to_SQL_mask(mask),
                        offset, limit)
                .stream().map(LogDTOMapper::to_log_dto).toList();
    }

    public List<LogDTO> find_logs_by_filename_mask(long program_id, @NonNull String mask, long offset, long limit) {
        return this.LOG_REPOSITORY.find_logs_by_program_id_and_filename_mask(program_id, convert_to_SQL_mask(mask),
                        offset, limit)
                .stream().map(LogDTOMapper::to_log_dto).toList();
    }

    public List<LogDTO> find_logs_by_method_name_mask(long program_id, @NonNull String mask, long offset, long limit) {
        return this.LOG_REPOSITORY.find_logs_by_program_id_and_method_name_mask(program_id, convert_to_SQL_mask(mask),
                        offset, limit)
                .stream().map(LogDTOMapper::to_log_dto).toList();
    }

    public List<LogDTO> find_logs_by_json_param_mask(long program_id, @NonNull String mask, long offset, long limit) {
        return this.LOG_REPOSITORY.find_logs_by_program_id_and_json_param_mask(program_id, convert_to_SQL_mask(mask),
                        offset, limit)
                .stream().map(LogDTOMapper::to_log_dto).toList();
    }

}
