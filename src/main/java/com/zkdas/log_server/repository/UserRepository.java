package com.zkdas.log_server.repository;

import com.zkdas.log_server.database.User;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

@Repository
public class UserRepository {
    private final DataSource _data_source;

    public UserRepository(DataSource data_source) {
        this._data_source = data_source;
    }


    /**
     * Находит пользователя в базе данных по username
     *
     * @param username имя пользователя
     * @return Сущность описывающую пользователя
     */
    public Optional<User> find_by_username(String username) {
        String sql = "SELECT id, nickname, first_name, last_name, patronymic, password_hash FROM users WHERE nickname = ?";

        try (Connection conn = this._data_source.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new User(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return Optional.empty();
    }

    public Optional<User> find_by_id(int id) {
        String sql = "SELECT id, nickname, first_name, last_name, patronymic, password_hash FROM users WHERE id = ?";

        try (Connection conn = this._data_source.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new User(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return Optional.empty();
    }

    public void delete_by_id(int user_id) {
        try {
            User.delete_by_id(this._data_source, user_id);
        } catch (SQLException ignored) {
        }
    }

    /**
     * Вставляет сущность пользователя в базу данных (создает новую запись)
     *
     * @param user сущность пользователя
     */
    public void save(User user) {
        try {
            if (user.is_new()) {
                user.insert(this._data_source);
            } else {
                user.update(this._data_source);
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }


}
