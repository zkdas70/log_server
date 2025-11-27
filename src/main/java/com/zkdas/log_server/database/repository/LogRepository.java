package com.zkdas.log_server.database.repository;

import com.zkdas.log_server.database.entity.LogEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Репозиторий для работы с логами программ.
 * <p>
 * Используется {@link JpaRepository} для базовых операций и кастомный метод
 * {@link #find_logs_by_program_id(int, long, long)} для получения логов по id программы.
 */
@Repository
public interface LogRepository extends JpaRepository<LogEntity, Long> {

    /**
     * Возвращает список логов, связанных с указанной программой.
     *
     * @param program_id id программы, для которой необходимо найти логи
     * @param offset    смещение относительно конца списка (0 = самая последняя строка)
     * @param limit     количество возвращаемых записей
     * @return список логов в порядке от новых к старым
     */
    @Query(value = """
            SELECT logs.* FROM program_logs
                JOIN logs ON program_logs.log_id = logs.id
            WHERE program_logs.program_id = :program_id
            ORDER BY logs.timestamp DESC
            OFFSET :offset
            LIMIT :limit
            """, nativeQuery = true)
    List<LogEntity> find_logs_by_program_id(
            @Param("program_id") int program_id,
            @Param("offset") long offset,
            @Param("limit") long limit
    );
}
