package com.zkdas.log_server.service;

import com.zkdas.log_server.database.User;
import com.zkdas.log_server.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Сервис для загрузки данных пользователя для Spring Security.
 * <p>
 * Реализует интерфейс {@link UserDetailsService} для предоставления
 * информации о пользователях при аутентификации.
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {
    /**
     * Репозиторий для работы с пользователями
     */
    private final UserRepository _USER_REPOSITORY;

    public CustomUserDetailsService(UserRepository user_repository) {
        this._USER_REPOSITORY = user_repository;
    }

    /**
     * Загружает пользователя по имени пользователя (username) для аутентификации.
     *
     * @param username имя пользователя
     * @return объект {@link UserDetails} с информацией о пользователе и его ролях
     * @throws UsernameNotFoundException если пользователь с указанным именем не найден
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = this._USER_REPOSITORY.find_by_username(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getUsername())
                .password(user.getPassword()) // уже захэшированный пароль
                .roles("user") // роль заглушка
                .build();
    }
}