package com.zkdas.log_server.database.repository;

import com.zkdas.log_server.database.entity.Program;
import com.zkdas.log_server.database.entity.permission.Group;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * Репозиторий для формирования связей между программами и группами.
 * <p>
 * Использует {@link EntityManager} для работы с JPA и напрямую JDBC для вставки данных
 * в таблицу {@code programs_to_groups}. Обеспечивает атомарность операций внутри транзакции Spring.
 */
@Repository
public class PTGRepository {
    // Внедрение EntityManager, который управляется Spring/JPA.
    @PersistenceContext
    private EntityManager _entity_manager;

    /**
     * Сохраняет связь между программой и группой в таблицу {@code programs_to_groups}.
     * <p>
     * Выполняется вставка через JDBC внутри текущей JPA-транзакции.
     * <ul>
     *     <li>Получается текущий {@link Connection} из сессии Hibernate.</li>
     *     <li>Подготавливается SQL-запрос вставки.</li>
     *     <li>Параметры {@code program_id} и {@code group_id} устанавливаются через {@link PreparedStatement}.</li>
     *     <li>Если возникает {@link SQLException}, он оборачивается в {@link RuntimeException},
     *     что позволяет Spring откатить транзакцию.</li>
     * </ul>
     *
     * @param program сущность программы
     * @param group   сущность группы
     * @throws RuntimeException при ошибке базы данных
     */
    @Transactional // Аннотация теперь использует контекст JPA/Hibernate
    public void save(Program program, Group group) {
        final String SQL_INSERT = "INSERT INTO programs_to_groups (program_id, group_id) VALUES (?, ?)";

        // 1. Получение текущего JDBC-соединения, связанного с активной JPA-транзакцией.
        // Это необходимо, чтобы ваши JDBC-операции были атомарны с JPA-операциями.
        Connection connection = this._entity_manager
                .unwrap(org.hibernate.Session.class) // Получаем сессию Hibernate
                .doReturningWork(conn -> conn); // Получаем Connection из сессии

        try (PreparedStatement prepared_statement = connection.prepareStatement(SQL_INSERT)) {

            prepared_statement.setLong(1, program.id());
            prepared_statement.setLong(2, group.id());

            prepared_statement.executeUpdate();

            // При возникновении SQLException, он оборачивается в RuntimeException,
            // что позволяет Spring/JPA инициировать откат всей транзакции.
        } catch (SQLException sql_exception) {
            throw new RuntimeException("Ошибка базы данных при сохранении связи.", sql_exception);
        }

    }
}