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

@Repository
public class PTGRepository {
    // Внедрение EntityManager, который управляется Spring/JPA.
    @PersistenceContext
    private EntityManager _entity_manager;

    /**
     * Метод гарантированно выполняется в рамках активной транзакции.
     * Если транзакция уже открыта (например, в сервисном слое),
     * этот метод присоединится к ней.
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