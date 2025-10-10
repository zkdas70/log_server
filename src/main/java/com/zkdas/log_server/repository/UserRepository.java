package com.zkdas.log_server.repository;

import com.zkdas.log_server.database.Log;
import com.zkdas.log_server.database.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Находит пользователя в базе данных по username
     *
     * @param username имя пользователя
     * @return Сущность описывающую пользователя
     */
    @Query(
            value = "SELECT * FROM users WHERE nickname = :username",
            nativeQuery = true
    )
    Optional<User> find_by_username(@Param("username") String username);

    @Query(
            value = "SELECT * FROM users WHERE id = :id",
            nativeQuery = true
    )
    Optional<User> find_by_id(@Param("id") int id);

//    /**
//     * Вставляет сущность пользователя в базу данных (создает новую запись)
//     *
//     * @param user сущность пользователя
//     */
//    void save(User user) {
//        try {
//            if (user.is_new()) {
//                user.insert(this._data_source);
//            } else {
//                user.update(this._data_source);
//            }
//
//        } catch (SQLException e) {
//            throw new RuntimeException(e);
//        }
//    }


}
