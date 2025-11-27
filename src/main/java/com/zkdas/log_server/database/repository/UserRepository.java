package com.zkdas.log_server.database.repository;

import com.zkdas.log_server.database.entity.user.UserEntity;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, Long> {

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
    Optional<UserEntity> find_by_username(@Param("username") String username);

    @Query(
            value = "SELECT * FROM users WHERE id = :id",
            nativeQuery = true
    )
    Optional<UserEntity> find_by_id(@Param("id") long id);

    @Transactional
    @Modifying
    @Query(
            value = """
                    UPDATE users
                    SET nickname = :nickname, first_name = :first_name,
                        last_name = :last_name, patronymic = :patronymic
                    where id = :id;
                    """,
            nativeQuery = true
    )
    void update(@Param("id") long user_id,
                @Param("nickname") String nickname, @Param("first_name") String first_name,
                @Param("last_name") String last_name, @Param("patronymic") String patronymic);

    @Transactional
    @Modifying
    @Query(
            value = """
                    UPDATE users
                    SET avatar_path = :avatar_path
                    where id = :id;
                    """,
            nativeQuery = true
    )
    void set_avatar_path(@Param("id") long user_id, @Param("avatar_path") String avatar_path);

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
