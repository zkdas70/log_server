package com.zkdas.log_server.handler;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;

@Component
public class DbChecker {
    private final Connection _connection;

    public DbChecker(DataSource data_source) throws SQLException {
        this._connection = data_source.getConnection();
    }

    @PostConstruct
    public void check() {
        try (Connection conn = _connection) {
            ResultSet rs = conn.createStatement().executeQuery("SELECT NOW()");
            if (rs.next()) {
                System.out.println("Подключение к БД работает, время: " + rs.getString(1));
            }
        } catch (Exception e) {
            System.err.println("Ошибка подключения: " + e.getMessage());
        }
    }
}


