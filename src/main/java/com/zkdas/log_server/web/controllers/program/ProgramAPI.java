package com.zkdas.log_server.web.controllers.program;

import com.zkdas.log_server.database.entity.user.CustomUserDetails;
import com.zkdas.log_server.database.repository.ProgramRepository;
import com.zkdas.log_server.web.dto.LimitOffsetDTO;
import com.zkdas.log_server.web.dto.program_dto.ProgramsViewDto;
import com.zkdas.log_server.web.dto.program_dto.ProgramsViewMapper;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST-контроллер для получения списка программ, доступных пользователю.
 * <p>
 * Использует аутентификацию через Spring Security ({@link AuthenticationPrincipal})
 * и принимает параметры постраничной выборки через {@link LimitOffsetDTO}.
 */
@RestController
@RequestMapping("/api/view/programs")
public class ProgramAPI {
    private final ProgramRepository _PROGRAM_REPOSITORY;

    public ProgramAPI(ProgramRepository program_repository) {
        this._PROGRAM_REPOSITORY = program_repository;
    }

    /**
     * Возвращает список программ, доступных текущему пользователю.
     * <p>
     * Параметры {@code limit} и {@code offset} передаются в теле запроса и валидируются.
     * При некорректных значениях будет автоматически возвращён ответ HTTP 400.
     *
     * @param user         текущий аутентифицированный пользователь
     * @param limit_offset DTO с параметрами постраничного вывода
     * @return список программ, доступных пользователю
     */
    @PostMapping("/get_programs")
    public List<ProgramsViewDto> get_programs(@AuthenticationPrincipal CustomUserDetails user,
                                              @Valid @RequestBody LimitOffsetDTO limit_offset) {
        return this._PROGRAM_REPOSITORY.find_all_available_user_programs(user.user_entity().id(),
                                                                         limit_offset.get_limit(),
                                                                         limit_offset.get_offset()).stream().map(
                ProgramsViewMapper::to_dto).toList();
    }

    @PostMapping("/find_programs/{program_name}")
    public List<ProgramsViewDto> find_programs(@AuthenticationPrincipal CustomUserDetails user,
                                               @Valid @RequestBody LimitOffsetDTO limit_offset,
                                               @PathVariable String program_name) {

        // преобразование стандартных масок в SQL
        String sql_mask = program_name
                .replace("*", "%")
                .replace("?", "_");

        // добавление маски для поиска по подстроке, если пользователь не указал их явно
        if (!sql_mask.contains("%") && !sql_mask.contains("_")) {
            sql_mask = String.format("%%%s%%", program_name);
        }

        return this._PROGRAM_REPOSITORY.find_by_name_mask_with_available_user(sql_mask,
                                                                              user.user_entity().id(),
                                                                              limit_offset.get_limit(),
                                                                              limit_offset.get_offset()).stream().map(
                ProgramsViewMapper::to_dto).toList();
    }
}
