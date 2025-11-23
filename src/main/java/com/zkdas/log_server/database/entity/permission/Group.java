package com.zkdas.log_server.database.entity.permission;

import jakarta.persistence.*;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.ColumnTransformer;
import org.hibernate.annotations.Type;

import java.time.OffsetDateTime;

@Getter
@Setter
@Entity
@Table(name = "groups")
public class Group {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Size(max = 255)
    @NotNull
    @Column(name = "name", nullable = false)
    private String name;

    @NotNull
    @ColumnDefault("now()")
    @Column(name = "created_at")
    private OffsetDateTime created_at;

    // AttributeConverter для корректного сопоставления Java ENUM
    // с PostgreSQL ENUM 'permission_type'.
    @Convert(converter = PermissionTypeConverter.class)
    @Column(name = "permission_type", nullable = false)
    // Указывается имя типа ENUM в бд
    @ColumnTransformer(write = "?::permission_type")
    private PermissionType permission_type;


}