package com.zkdas.log_server.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

/**
 * Конфигурация источника данных.
 * <p>
 * Отвечает за настройку и создание пула соединений HikariCP.
 * Значения для подключения (url, user, password) берутся из application.yml.
 * Бин DataSource будет использован JPA и Spring Data для работы с базой.
 */
@Configuration
public class DatabaseConfig {
    // Логгер для вывода информации в консоль
    private static final Logger _LOGGER = LoggerFactory.getLogger(DatabaseConfig.class);

    /**
     * Создание пула соединений (DataSource).
     * <p>
     * Используется HikariCP, так как он является самым быстрым и стабильным пулом соединений
     * для Spring Boot. Настройки задаются вручную.
     *
     * @param url      JDBC-URL базы данных (берётся из application.yml)
     * @param user     имя пользователя БД (берётся из application.yml)
     * @param password пароль пользователя БД (берётся из application.yml)
     * @return DataSource, управляемый Spring-контейнером
     */
    @Bean
    public DataSource data_source(
            @Value("${datasource.url}") String url,
            @Value("${datasource.username}") String user,
            @Value("${datasource.password}") String password) {
        HikariConfig config = new HikariConfig();

        // Установка параметров подключения
        config.setJdbcUrl(url); // JDBC-ссылка к БД
        config.setUsername(user);
        config.setPassword(password);

        // Настройка параметров пула
        config.setMaximumPoolSize(10); // размер пула
        config.setMinimumIdle(2); // минимальное количество "спящих" соединений
        config.setIdleTimeout(30000); // время ожидания перед закрытием неиспользуемого соединения
        config.setMaxLifetime(1800000); // максимальное "время жизни" соединения (мс)

        // Создание пула на основе конфигурации
        HikariDataSource data_source = new HikariDataSource(config);

        _LOGGER.info("создан пул для работы с базой данных");

        return data_source;
    }
}
