package com.zkdas.log_server.web.controllers.log;

import com.zkdas.log_server.external_api.dto.LogDTO;
import com.zkdas.log_server.web.dto.LimitOffsetDTO;
import com.zkdas.log_server.web.dto.SearchQueryDTO;
import com.zkdas.log_server.web.service.LogService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/view/search_logs/")
class LogTableAPIController {
    private final LogService LOG_SERVICE;


    LogTableAPIController(LogService logService) {
        this.LOG_SERVICE = logService;
    }

    @PostMapping("/{program_id}/all")
    List<LogDTO> get_all(@Valid @RequestBody LimitOffsetDTO search_dto,
                         @PathVariable long program_id) {

        return this.LOG_SERVICE.find_logs_by_program_id(program_id,
                search_dto.get_offset(),
                search_dto.get_limit());
    }

    @PostMapping("/{program_id}/by-logger-name")
    List<LogDTO> get_by_logger_name(@Valid @RequestBody SearchQueryDTO search_dto,
                                    @PathVariable long program_id) {

        return this.LOG_SERVICE.find_logs_by_logger_mask(program_id, search_dto.get_search_query(),
                search_dto.get_offset(),
                search_dto.get_limit());
    }

    @PostMapping("/{program_id}/by-filename-mask")
    List<LogDTO> get_by_filename_mask(@Valid @RequestBody SearchQueryDTO search_dto,
                                      @PathVariable long program_id) {

        return this.LOG_SERVICE.find_logs_by_filename_mask(program_id, search_dto.get_search_query(),
                search_dto.get_offset(),
                search_dto.get_limit());
    }

    @PostMapping("/{program_id}/by-method-name-mask")
    List<LogDTO> get_by_method_name_mask(@Valid @RequestBody SearchQueryDTO search_dto,
                                         @PathVariable long program_id) {

        return this.LOG_SERVICE.find_logs_by_method_name_mask(program_id, search_dto.get_search_query(),
                search_dto.get_offset(),
                search_dto.get_limit());
    }

    @PostMapping("/{program_id}/by-message-mask")
    List<LogDTO> get_by_message_mask(@Valid @RequestBody SearchQueryDTO search_dto,
                                     @PathVariable long program_id) {

        return this.LOG_SERVICE.find_logs_by_message_mask(program_id, search_dto.get_search_query(),
                search_dto.get_offset(),
                search_dto.get_limit());
    }

    @PostMapping("/{program_id}/by-json-param-mask")
    List<LogDTO> get_by_json_param_mask(@Valid @RequestBody SearchQueryDTO search_dto,
                                        @PathVariable long program_id) {

        return this.LOG_SERVICE.find_logs_by_json_param_mask(program_id, search_dto.get_search_query(),
                search_dto.get_offset(),
                search_dto.get_limit());
    }

}
