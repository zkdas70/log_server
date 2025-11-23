package com.zkdas.log_server.database.repository;

import com.zkdas.log_server.database.entity.permission.Group;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Репозиторий для работы с группами доступа.
 * <p>
 * Использует {@link JpaRepository} для стандартных CRUD-операций
 * и кастомный метод для получения групп пользователя с постраничной выборкой.
 */
public interface GroupRepository extends JpaRepository<Group, Long> {
    /**
     * Возвращает список групп, в которых состоит указанный пользователь.
     * <p>
     * Выполняется SQL-запрос с внутренним соединением таблицы групп {@code groups}
     * и таблицы связей {@code users_to_groups}.
     * Результаты сортируются по возрастанию {@code g.id}.
     * <p>
     * Постраничная выборка обеспечивается через параметры {@code limit} и {@code offset}.
     * Если пользователь не состоит ни в одной группе, метод вернёт пустой список.
     *
     * @param user_id идентификатор пользователя
     * @param limit   максимальное количество возвращаемых записей
     * @param offset  смещение относительно начала выборки
     * @return список групп пользователя
     */
    @Query(value = """
            SELECT g.* FROM groups g
            INNER JOIN
                users_to_groups utg ON g.id = utg.group_id
            WHERE
                utg.user_id = :user_id
            ORDER BY
                g.id
            LIMIT
                :limit
            OFFSET
                :offset;
            """, nativeQuery = true)
    List<Group> find_user_groups(@Param("user_id") long user_id, @Param("limit") int limit, @Param("offset") int offset);
}
