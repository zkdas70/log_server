package com.zkdas.log_server.database.repository;

import com.zkdas.log_server.database.entity.ProgramEntity;
import com.zkdas.log_server.database.entity.ProgramsViewDto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Репозиторий для работы с программами.
 * <p>
 * Использует {@link JpaRepository} для стандартных операций CRUD над сущностью {@link ProgramEntity}.
 * Также содержит кастомные методы для выборки данных напрямую из таблицы {@code programs}
 * и представления {@code programs_view}.
 */
@Repository
public interface ProgramRepository extends JpaRepository<ProgramEntity, Integer> {

    /**
     * Возвращает программу по её идентификатору.
     * <p>
     * Выполняется запрос к таблице {@code programs}, выбирающий только поля {@code id} и {@code name}.
     * При отсутствии записи возвращается пустой {@link Optional}.
     *
     * @param program_id идентификатор программы
     * @return {@link Optional} с найденной программой или пустое значение, если программа отсутствует
     */
    @Query(value = """
            SELECT * FROM programs WHERE programs.id = :program_id
            """, nativeQuery = true)
    Optional<ProgramEntity> find_program_by_id(@Param("program_id") int program_id);

    /**
     * Возвращает список программ из представления созданных пользователем {@code programs_view}.
     * <p>
     * Результаты сортируются по возрастанию {@code id}.
     * Для постраничной выборки используются параметры {@code limit} и {@code offset}.
     * Если в выборке нет данных (например, смещение превышает количество строк), вернётся пустой список.
     *
     * @param user_id id пользователя
     * @param limit   максимальное количество возвращаемых записей
     * @param offset  смещение относительно начала списка
     * @return список программ в виде {@link ProgramsViewDto}
     */
    @Query(value = """
            SELECT * FROM programs_view
            WHERE author_id = :user_id
            ORDER BY id LIMIT :limit OFFSET :offset;
            """, nativeQuery = true)
    List<ProgramsViewDto> find_all_user_programs(@Param("user_id") long user_id, @Param("limit") int limit, @Param("offset") int offset);

//    @Query(value = """
//            SELECT * FROM programs_view
//                WHERE id IN (SELECT program_id FROM programs_to_permissions
//                    WHERE permission_id IN (SELECT permission_id FROM groups_to_permissions
//                        WHERE group_id IN (SELECT group_id FROM users_to_groups
//                            WHERE user_id = :user_id
//                        )
//                    )
//                )
//            ORDER BY id LIMIT :limit OFFSET :offset;
//            """, nativeQuery = true)

    /**
     * Возвращает список программ, доступных пользователю через его группы.
     * <p>
     * Алгоритм работы:
     * <ul>
     *     <li>Соединяются программы с их группами ({@code programs_to_groups}).</li>
     *     <li>Соединяются группы с пользователями ({@code users_to_groups}).</li>
     *     <li>Фильтруются программы, доступные конкретному пользователю.</li>
     * </ul>
     * Результаты сортируются по возрастанию {@code id}.
     * Параметры {@code limit} и {@code offset} обеспечивают постраничную выборку.
     *
     * @param user_id идентификатор пользователя
     * @param limit   максимальное количество возвращаемых записей
     * @param offset  смещение относительно начала списка
     * @return список доступных пользователю программ
     */
    @Query(value = """       
            SELECT
                pv.*
            FROM
                programs_view pv
            -- соединение программ с их группами
            INNER JOIN
                programs_to_groups ptg ON ptg.program_id = pv.id
            -- соединение групп с пользователями
            INNER JOIN
                users_to_groups utg ON ptg.group_id = utg.group_id
            -- фильтрация по конкретному пользователю
            WHERE
                utg.user_id = :user_id
            ORDER BY
                pv.id
            LIMIT
                :limit
            OFFSET
                :offset;
            """, nativeQuery = true)
    List<ProgramsViewDto> find_all_available_user_programs(@Param("user_id") long user_id, @Param("limit") int limit, @Param("offset") int offset);

    /**
     * Возвращает список программ по частичному совпадению имени.
     * <p>
     * Фильтрация выполняется без учёта регистра.
     * Результаты сортируются по возрастанию {@code id}.
     * Постраничная выборка осуществляется через параметры {@code limit} и {@code offset}.
     *
     * @param name_part часть имени программы для поиска
     * @param limit     максимальное количество возвращаемых записей
     * @param offset    смещение относительно начала списка
     * @return список программ, имя которых содержит {@code name_part}
     */
    @Query(value = """       
            SELECT
                pv.*
            FROM
                programs_view pv
            -- соединение программ с их группами
            INNER JOIN
                programs_to_groups ptg ON ptg.program_id = pv.id
            -- соединение групп с пользователями
            INNER JOIN
                users_to_groups utg ON ptg.group_id = utg.group_id
            WHERE
                utg.user_id = :user_id AND LOWER(pv.program_name) LIKE LOWER(:name_part)
            ORDER BY
                pv.id
            LIMIT
                :limit
            OFFSET
                :offset;
            """, nativeQuery = true)
    List<ProgramsViewDto> find_by_name_mask_with_available_user(@Param("name_part") String name_part, @Param("user_id") long user_id,
                                                                @Param("limit") int limit, @Param("offset") int offset);

    @Query(value = """       
            SELECT
                pv.*
            FROM
                programs_view pv
            -- соединение программ с их группами
            INNER JOIN
                programs_to_groups ptg ON ptg.program_id = pv.id
            WHERE
                ptg.group_id = :group_id AND LOWER(pv.program_name) LIKE LOWER(:name_part)
            ORDER BY
                pv.id
            LIMIT
                :limit
            OFFSET
                :offset;
            """, nativeQuery = true)
    List<ProgramsViewDto> find_by_name_mask_in_group(@Param("name_part") String name_part, @Param("group_id") long group_id,
                                                     @Param("limit") int limit, @Param("offset") int offset);
}
