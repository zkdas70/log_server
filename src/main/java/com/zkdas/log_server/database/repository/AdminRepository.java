package com.zkdas.log_server.database.repository;

import com.zkdas.log_server.database.entity.AdminEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface AdminRepository extends JpaRepository<AdminEntity, Long> {
    @Query(value = "SELECT * FROM admins WHERE user_id = :user_id", nativeQuery = true)
    Optional<AdminEntity> is_admin(@Param("user_id") Long user_id);
}
