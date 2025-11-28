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
            SELECT logs.* FROM logs
            WHERE program_id = :program_id
            ORDER BY logs.timestamp DESC
            OFFSET :offset
            LIMIT :limit
            """, nativeQuery = true)
    List<LogEntity> find_logs_by_program_id(
            @Param("program_id") long program_id,
            @Param("offset") long offset,
            @Param("limit") long limit
    );

    @Query(value = """
            SELECT logs.* FROM logs
            WHERE program_id = :program_id AND logger_name LIKE :mask
            ORDER BY logs.timestamp DESC
            OFFSET :offset
            LIMIT :limit
            """, nativeQuery = true)
    List<LogEntity> find_logs_by_program_id_and_logger_mask(
            @Param("program_id") long program_id,
            @Param("mask") String mask,
            @Param("offset") long offset,
            @Param("limit") long limit
    );

    @Query(value = """
            SELECT logs.* FROM logs
            WHERE program_id = :program_id AND message LIKE :mask
            ORDER BY logs.timestamp DESC
            OFFSET :offset
            LIMIT :limit
            """, nativeQuery = true)
    List<LogEntity> find_logs_by_program_id_and_message_mask(
            @Param("program_id") long program_id,
            @Param("mask") String mask,
            @Param("offset") long offset,
            @Param("limit") long limit
    );

    @Query(value = """
            SELECT logs.* FROM logs
            WHERE program_id = :program_id AND filename LIKE :mask
            ORDER BY logs.timestamp DESC
            OFFSET :offset
            LIMIT :limit
            """, nativeQuery = true)
    List<LogEntity> find_logs_by_program_id_and_filename_mask(
            @Param("program_id") long program_id,
            @Param("mask") String mask,
            @Param("offset") long offset,
            @Param("limit") long limit
    );

    @Query(value = """
            SELECT logs.* FROM logs
            WHERE program_id = :program_id AND method_name LIKE :mask
            ORDER BY logs.timestamp DESC
            OFFSET :offset
            LIMIT :limit
            """, nativeQuery = true)
    List<LogEntity> find_logs_by_program_id_and_method_name_mask(
            @Param("program_id") long program_id,
            @Param("mask") String mask,
            @Param("offset") long offset,
            @Param("limit") long limit
    );

    @Query(value = """
            SELECT logs.* FROM logs
            WHERE program_id = :program_id AND json_params LIKE :mask
            ORDER BY logs.timestamp DESC
            OFFSET :offset
            LIMIT :limit
            """, nativeQuery = true)
    List<LogEntity> find_logs_by_program_id_and_json_param_mask(
            @Param("program_id") long program_id,
            @Param("mask") String mask,
            @Param("offset") long offset,
            @Param("limit") long limit
    );

    @Query(value = """
            SELECT
                logger_name,
                COUNT(id) AS error_count
            FROM
                logs
            WHERE
                program_id = :program_id
                AND
                timestamp >= CURRENT_DATE - INTERVAL '1 HOUR' * :interval_hovers
                AND
                level IN ('ERROR', 'CRITICAL')
            GROUP BY
                logger_name
            HAVING
                COUNT(id) > :min_error_count
            ORDER BY
                error_count DESC
            LIMIT :limit
            OFFSET :offset;
            """, nativeQuery = true)
    List<LogEntity> find_error_loggers(long program_id, int min_error_count,  int interval_hovers, long offset, long limit);


}
