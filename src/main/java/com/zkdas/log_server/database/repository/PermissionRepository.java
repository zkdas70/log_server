package com.zkdas.log_server.database.repository;

import com.zkdas.log_server.database.entity.permission.Permission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PermissionRepository extends JpaRepository<Permission, Long> {
//    @Modifying
//    @Transactional
//    @Query(value ="INSERT INTO permissions (name, type) VALUES (:name, :type)", nativeQuery = true)
//    Optional<Permission> create_permission(@Param("name") String name, @Param("type")String type);

    @Query(value = """
            SELECT p.* FROM permissions p
            INNER JOIN
                users u ON u.id = :user_id
            INNER JOIN
                users_to_groups utp ON utp.user_id = u.id
            INNER JOIN
                groups_to_permissions gtp ON gtp.group_id = utp.group_id
            WHERE p.id = gtp.permission_id
            ORDER BY
                p.id
            LIMIT
                :limit
            OFFSET
                :offset;
            """, nativeQuery = true)
    List<Permission> find_permissions_bu_user_id(@Param("user_id") long user_id, @Param("limit") int limit, @Param("offset") int offset);


    @Query(value = """
            SELECT p.* FROM permissions p
            INNER JOIN
                groups_to_permissions gtp ON gtp.group_id = :group_id
            WHERE p.id = gtp.permission_id
            ORDER BY
                p.id
            LIMIT
                :limit
            OFFSET
                :offset;
            """, nativeQuery = true)
    List<Permission> find_permissions_bu_group_id(@Param("group_id") long group_id, @Param("limit") int limit, @Param("offset") int offset);
}
