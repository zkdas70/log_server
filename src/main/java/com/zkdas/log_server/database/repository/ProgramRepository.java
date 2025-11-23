package com.zkdas.log_server.database.repository;

import com.zkdas.log_server.database.entity.ProgramsView;
import com.zkdas.log_server.database.entity.SafeProgram;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Репозиторий для работы с программами.
 * <p>
 * Использует {@link JpaRepository} для стандартных операций CRUD над сущностью {@link SafeProgram}.
 * Также содержит кастомные методы для выборки данных напрямую из таблицы {@code programs}
 * и представления {@code programs_view}.
 */
@Repository
public interface ProgramRepository extends JpaRepository<SafeProgram, Integer> {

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
            SELECT id, name FROM programs WHERE programs.id = :program_id
            """, nativeQuery = true)
    Optional<SafeProgram> find_program_by_id(@Param("program_id") int program_id);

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
     * @return список программ в виде {@link ProgramsView}
     */
    @Query(value = """
            SELECT * FROM programs_view
            WHERE author_id = :user_id
            ORDER BY id LIMIT :limit OFFSET :offset;
            """, nativeQuery = true)
    List<ProgramsView> find_all_user_programs(@Param("user_id") long user_id, @Param("limit") int limit, @Param("offset") int offset);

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
    @Query(value = """       
            SELECT
                pv.*
            FROM
                programs_view pv
            -- соединение программ с их разрешениями
            INNER JOIN
                programs_to_permissions ptp ON pv.id = ptp.program_id
            -- соединение разрешений с группами
            INNER JOIN
                groups_to_permissions gtp ON ptp.permission_id = gtp.permission_id
            -- соединение групп с пользователями
            INNER JOIN
                users_to_groups utg ON gtp.group_id = utg.group_id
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
    List<ProgramsView> find_all_available_user_programs(@Param("user_id") long user_id, @Param("limit") int limit, @Param("offset") int offset);
}
