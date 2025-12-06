package com.zkdas.log_server.web.service;

import com.zkdas.log_server.database.entity.PermissionType;
import com.zkdas.log_server.database.entity.user.AdminLevel;
import com.zkdas.log_server.database.entity.user.CustomUserDetails;
import com.zkdas.log_server.database.entity.user.RawUserDto;
import com.zkdas.log_server.database.entity.user.UserEntity;
import com.zkdas.log_server.database.repository.AdminRepository;
import com.zkdas.log_server.database.repository.UTGRepository;
import com.zkdas.log_server.database.repository.UserRepository;
import jakarta.persistence.NoResultException;
import lombok.NonNull;
import org.apache.coyote.BadRequestException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Сервис для загрузки и управления данными пользователей в контексте Spring Security.
 *
 * <p>Предоставляет функциональность:
 * <ul>
 *     <li>Загрузка пользователя по имени для аутентификации</li>
 *     <li>Определение типа прав пользователя в группе</li>
 *     <li>Создание нового пользователя</li>
 *     <li>Обновление пароля и критически важных данных пользователя</li>
 *     <li>Обновление некритичных полей профиля</li>
 * </ul>
 *
 * <p>Реализует интерфейс {@link UserDetailsService} и используется Spring Security
 * для получения параметров пользователя при входе в систему.
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {
    private final AdminRepository _ADMIN_REPOSITORY;
    private final PasswordEncoder _PASSWORD_ENCODER;
    /**
     * Репозиторий для работы с пользователями
     */
    private final UserRepository _USER_REPOSITORY;
    private final UTGRepository _UTG_REPOSITORY;

    public CustomUserDetailsService(UserRepository user_repository, AdminRepository admin_repository,
                                    PasswordEncoder passwordEncoder, UTGRepository utgRepository) {
        this._USER_REPOSITORY = user_repository;
        this._ADMIN_REPOSITORY = admin_repository;
        this._PASSWORD_ENCODER = passwordEncoder;
        this._UTG_REPOSITORY = utgRepository;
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
        UserEntity user = this._USER_REPOSITORY.find_by_username(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        return this._ADMIN_REPOSITORY.is_admin(user.id())
                .map(admin -> {
                    if (admin.is_root()) {
                        return new CustomUserDetails(user, AdminLevel.ROOT);
                    } else {
                        return new CustomUserDetails(user, AdminLevel.ADMIN);
                    }
                })
                .orElse(new CustomUserDetails(user));
    }


    public PermissionType get_permission_type(long group_id, long user_id) throws NoResultException {
        return this._UTG_REPOSITORY.get_user_group_role(group_id, user_id);
    }

    /**
     * Возвращает null, если переданное значение пустое.
     */
    private static String _null_if_empty(String value) {
        return value == null || value.isEmpty() ? null : value;
    }

    /**
     * Возвращает старое значение, если новое установлено в null.
     */
    private static <T> T _old_if_new_null(T old_obj, T new_obj) {
        if (new_obj == null) {
            return old_obj;
        }
        return new_obj;
    }

    /**
     * Создаёт нового пользователя на основе RawUserDto.
     *
     * @param user_dto входные данные пользователя
     */
    public void create_user(@NonNull RawUserDto user_dto) {
        var user_entity = new UserEntity();

        this._update_entity_important_fields(user_entity, user_dto);
        this._update_entity_unimportant_fields(user_entity, user_dto);

        this._USER_REPOSITORY.save(user_entity);
    }

    /**
     * Обновляет критически важные данные пользователя (пароль или ник),
     * предварительно проверяя корректность переданного пароля.
     *
     * @param user_id  идентификатор пользователя
     * @param password текущий пароль для проверки
     * @param user_dto новые данные пользователя
     * @throws BadRequestException если пароль неверный
     */
    public void update_user_password_or_nick(long user_id, String password,
                                             @NonNull RawUserDto user_dto) throws BadRequestException {
        var user_entity = this._USER_REPOSITORY.find_by_id(user_id).orElseThrow(
                () -> new UsernameNotFoundException("User not found: " + user_id));

        if (!this._PASSWORD_ENCODER.matches(password, user_entity.password_hash())) {
            throw new BadRequestException("Invalid password");
        }

        this._update_entity_important_fields(user_entity, user_dto);
        this._update_entity_unimportant_fields(user_entity, user_dto);

        this._USER_REPOSITORY.save(user_entity);
    }

    /**
     * Обновляет некритичные поля профиля пользователя.
     *
     * @param user_id идентификатор пользователя
     * @param user_dto данные с новыми значениями
     */
    public void update_user_unimportant_fields(long user_id, @NonNull RawUserDto user_dto){
        var user_entity = this._USER_REPOSITORY.find_by_id(user_id).orElseThrow(
                () -> new UsernameNotFoundException("User not found: " + user_id));

        this._update_entity_unimportant_fields(user_entity, user_dto);

        this._USER_REPOSITORY.save(user_entity);
    }

    public void set_user_avatar_path(CustomUserDetails user, String avatar_path) {
        this._USER_REPOSITORY.set_avatar_path(user.user_entity().id(), avatar_path);

        user.user_entity().avatar_path(avatar_path);
    }

    /**
     * Обновляет критически важные поля пользователя в сущности (из бд, не вносит изменений в бд): ник и пароль.
     *
     * @param entity обновляемый пользователь
     * @param dro входные данные
     */
    private void _update_entity_important_fields(UserEntity entity, RawUserDto dro) {
        entity.nickname(dro.nickname());
        entity.password_hash(this._PASSWORD_ENCODER.encode(dro.raw_password()));
    }

    /**
     * Обновляет некритичные поля пользователя: имя, фамилию, отчество.
     * Пустые строки интерпретируются как null.
     *
     * @param entity обновляемый пользователь
     * @param dro входные данные
     */
    private void _update_entity_unimportant_fields(UserEntity entity, RawUserDto dro) {
        entity.first_name(_old_if_new_null(entity.first_name(), _null_if_empty(dro.first_name())));
        entity.last_name(_old_if_new_null(entity.last_name(), _null_if_empty(dro.last_name())));
        entity.patronymic(_old_if_new_null(entity.patronymic(), _null_if_empty(dro.patronymic())));
    }
}