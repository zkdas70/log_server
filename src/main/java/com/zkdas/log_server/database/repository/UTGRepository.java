package com.zkdas.log_server.database.repository;

import com.zkdas.log_server.database.entity.permission.Group;
import com.zkdas.log_server.database.entity.user.UnSafeUser;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

@Repository
public class UTGRepository {

    // Приватные члены должны начинаться с нижнего подчеркивания
    // Внедрение EntityManager для доступа к текущему JPA-контексту
    @PersistenceContext
    private EntityManager _entity_manager;

    // Конструктор с DataSource больше не нужен, но оставлен пустым
    // для сохранения структуры, хотя _DATA_SOURCE удален.
    public UTGRepository() {
        // Здесь можно было бы оставить поле _data_source для других нужд,
        // но для данного метода используется _entity_manager.
    }

    /**
     * Выполняется сохранение связи пользователя и группы, присоединяясь к
     * существующей JPA-транзакции.
     * При нарушении целостности данных происходит выброс RuntimeException
     * для инициирования отката всей транзакции.
     */
    @Transactional // Гарантирует присоединение к существующей транзакции или создание новой
    public void save(UnSafeUser unsafe_user, Group group) {
        final String SQL_INSERT = "INSERT INTO users_to_groups (user_id, group_id) VALUES (?, ?)";

        // 1. Получение текущего JDBC-соединения, связанного с активной JPA-транзакцией.
        // Используется unwrap для доступа к Connection, управляемому Hibernate.
        Connection connection = this._entity_manager
                .unwrap(org.hibernate.Session.class)
                .doReturningWork(conn -> conn);

        try (PreparedStatement prepared_statement = connection.prepareStatement(SQL_INSERT)) {

            prepared_statement.setLong(1, unsafe_user.id());
            prepared_statement.setLong(2, group.id());

            prepared_statement.executeUpdate();

            // Выполняется преобразование проверяемого SQLException в RuntimeException
            // для обеспечения отката транзакции Spring.
        } catch (SQLException sql_exception) {
            throw new RuntimeException("Произошла ошибка базы данных при сохранении связи пользователя и группы.", sql_exception);
        }
    }
}