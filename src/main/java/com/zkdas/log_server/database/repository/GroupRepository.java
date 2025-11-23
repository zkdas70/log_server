package com.zkdas.log_server.database.repository;

import com.zkdas.log_server.database.entity.permission.Group;
import com.zkdas.log_server.database.entity.user.UnSafeUser;
import org.apache.catalina.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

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
    List<Group> find_user_groups(@Param("user_id") long user_id, @Param("limit") int limit, @Param("offset") long offset);

    @Query(value = """
            SELECT u.* FROM users u
            INNER JOIN
                users_to_groups utg ON u.id = utg.user_id
            WHERE
                utg.group_id = :group_id
            ORDER BY
                u.id
            LIMIT
                :limit
            OFFSET
                :offset;
            """, nativeQuery = true)
    List<UnSafeUser> find_group_users(@Param("group_id") long group_id, @Param("limit") int limit, @Param("offset") long offset);

    @Query(value = "SELECT * FROM groups WHERE id = :group_id", nativeQuery = true)
    Optional<Group> get_by_id(@Param("group_id") long group_id);

    @Modifying
    @Query(value = """
            DELETE FROM users_to_groups WHERE group_id = :group_id AND user_id = :user_id
            """, nativeQuery = true)
    void remove_user_from_group(@Param("group_id") long group_id, @Param("user_id") long user_id);
}
