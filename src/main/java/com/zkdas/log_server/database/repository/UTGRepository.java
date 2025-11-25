package com.zkdas.log_server.database.repository;

import com.zkdas.log_server.database.entity.Group;
import com.zkdas.log_server.database.entity.permission.PermissionType;
import com.zkdas.log_server.database.entity.user.UnSafeUser;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
public class UTGRepository {
    @PersistenceContext
    private EntityManager _entity_manager;

    @Transactional
    public void save(UnSafeUser user_entity, Group group_entity, PermissionType permission_type) {
        this._entity_manager.createNativeQuery("""
                            INSERT INTO users_to_groups (user_id, group_id, permission_type)
                            VALUES (:user_id, :group_id, :permission_type)
                        """)
                .setParameter("user_id", user_entity.id())
                .setParameter("group_id", group_entity.id())
                .setParameter("permission_type", permission_type.convert_to_db_column())
                .executeUpdate();
    }

    @Transactional
    public void remove_user_from_group(long group_id, long user_id) {
        this._entity_manager.createNativeQuery("""
                            DELETE FROM users_to_groups WHERE group_id = :group_id AND user_id = :user_id
                        """)
                .setParameter("group_id", group_id)
                .setParameter("user_id", user_id)
                .executeUpdate();
    }


    public PermissionType get_user_group_role(long group_id, long user_id) throws NoResultException {
        try {
            // Создается нативный SQL-запрос для извлечения permission_type.
            String permission_type = (String) this._entity_manager.createNativeQuery("""
                SELECT permission_type FROM users_to_groups
                WHERE group_id = :group_id AND user_id = :user_id
            """)
                    .setParameter("group_id", group_id)
                    .setParameter("user_id", user_id)
                    // Извлекается единственный результат.
                    .getSingleResult();

            // Если результат найден, он оборачивается в Optional.
            return PermissionType.convert_from_db_column(permission_type);

        } catch (NoResultException e) {
            throw  new NoResultException(e.getMessage());
        }
    }
}
