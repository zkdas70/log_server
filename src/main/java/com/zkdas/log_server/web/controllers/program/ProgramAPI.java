package com.zkdas.log_server.web.controllers.program;

import com.zkdas.log_server.database.entity.ProgramsViewDto;
import com.zkdas.log_server.database.entity.user.CustomUserDetails;
import com.zkdas.log_server.database.repository.ProgramRepository;
import com.zkdas.log_server.web.dto.LimitOffsetDTO;
import com.zkdas.log_server.web.service.GroupService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.zkdas.log_server.database.utils.MaskTransformer.convert_to_SQL_mask;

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
    private final GroupService _GROUP_SERVICE;

    public ProgramAPI(ProgramRepository program_repository, GroupService groupService) {
        this._PROGRAM_REPOSITORY = program_repository;
        this._GROUP_SERVICE = groupService;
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
                                                                         limit_offset.get_offset());
    }

    @PostMapping("/find_programs/{program_name_mask}")
    public List<ProgramsViewDto> find_programs(@AuthenticationPrincipal CustomUserDetails user,
                                               @Valid @RequestBody LimitOffsetDTO limit_offset,
                                               @PathVariable String program_name_mask) {


        return this._PROGRAM_REPOSITORY.find_by_name_mask_with_available_user(convert_to_SQL_mask(program_name_mask),
                                                                              user.user_entity().id(),
                                                                              limit_offset.get_limit(),
                                                                              limit_offset.get_offset());
    }


    @PostMapping("/get_group_programs/{group_id}")
    public List<ProgramsViewDto> get_groups_programs(@AuthenticationPrincipal CustomUserDetails user,
                                                     @Valid @RequestBody LimitOffsetDTO limit_offset,
                                                     @PathVariable long group_id) {
        return this._GROUP_SERVICE.get_all_group_programs(group_id, limit_offset.get_limit(),
                                                          limit_offset.get_offset());
    }


    @PostMapping("/find_programs_in_group/{group_id}/{program_name_mask}")
    public List<ProgramsViewDto> find_programs_in_group(@AuthenticationPrincipal CustomUserDetails user,
                                                        @Valid @RequestBody LimitOffsetDTO limit_offset,
                                                        @PathVariable long group_id,
                                                        @PathVariable String program_name_mask) {
        return this._GROUP_SERVICE.find_by_name_mask_group_programs(group_id, program_name_mask,
                                                                    limit_offset.get_limit(),
                                                                    limit_offset.get_offset());
    }
}
