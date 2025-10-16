package com.zkdas.log_server.config;

import jakarta.persistence.EntityManagerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;

/**
 * Конфигурация JPA для проекта.
 * <p>
 * Настраивается EntityManagerFactory и TransactionManager.
 * Используется кастомный DataSource (HikariCP), предоставленный классом DatabaseConfig.
 * Hibernate не управляет схемой базы данных, используется только как JPA-провайдер.
 */
@Configuration
@EnableTransactionManagement // включается поддержка транзакций Spring
@EnableJpaRepositories(basePackages = "com.zkdas.log_server.database.repository")
// указывается пакет, где находятся интерфейсы Repository
public class JpaConfig {

    // Внедряется DataSource, созданный в DatabaseConfig
    private final DataSource _DATA_SOURCE;

    public JpaConfig(DataSource data_source) {
        this._DATA_SOURCE = data_source;
    }

    /**
     * Фабрика EntityManager.
     * <p>
     * Отвечает за создание менеджеров сущностей, которые выполняют операции над Entity.
     * Используется HibernateJpaVendorAdapter для интеграции с Hibernate.
     * <p>
     * Настройки:
     * <ul>
     *      <li>- hibernate.hbm2ddl.auto = none - Hibernate не создаёт и не изменяет таблицы</li>
     *      <li>- hibernate.show_sql = true - SQL-запросы выводятся в лог</li>
     *      <li>- hibernate.format_sql = true - SQL-запросы форматируются для удобства чтения</li>
     * </ul>
     */
    @Bean
    public LocalContainerEntityManagerFactoryBean entityManagerFactory() {
        LocalContainerEntityManagerFactoryBean emf = new LocalContainerEntityManagerFactoryBean();

        // Подключение касторного DataSource
        emf.setDataSource(this._DATA_SOURCE);

        // Указание пакета, где находятся Entity-классы
        emf.setPackagesToScan("com.zkdas.log_server.database");

        // Hibernate как JPA-провайдер
        emf.setJpaVendorAdapter(new HibernateJpaVendorAdapter());

        return emf;
    }

    /**
     * TransactionManager.
     * <p>
     * Управляет транзакциями JPA в приложении.
     * Использует EntityManagerFactory для создания транзакционных контекстов.
     */
    @Bean
    public JpaTransactionManager transactionManager(EntityManagerFactory emf) {
        return new JpaTransactionManager(emf);
    }
}
