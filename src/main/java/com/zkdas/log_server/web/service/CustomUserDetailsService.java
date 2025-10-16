package com.zkdas.log_server.web.service;

import com.zkdas.log_server.database.entity.user.CustomUserDetails;
import com.zkdas.log_server.database.entity.user.UnSafeUser;
import com.zkdas.log_server.database.repository.AdminRepository;
import com.zkdas.log_server.database.repository.UserRepository;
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
    private final AdminRepository _ADMIN_REPOSITORY;
    /**
     * Репозиторий для работы с пользователями
     */
    private final UserRepository _USER_REPOSITORY;

    public CustomUserDetailsService(UserRepository user_repository, AdminRepository admin_repository) {
        this._USER_REPOSITORY = user_repository;
        this._ADMIN_REPOSITORY = admin_repository;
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
        UnSafeUser user = this._USER_REPOSITORY.find_by_username(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        CustomUserDetails user_details = new CustomUserDetails(user);

        if (this._ADMIN_REPOSITORY.is_admin(user.id())){
            user_details.add_role("ADMIN");
        }

        return user_details;
    }
}