package com.zkdas.log_server.database.entity.permission;

import jakarta.persistence.*;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.time.OffsetDateTime;

@Getter
@Setter
@Entity
@Table(name = "groups")
public class Group {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @Size(max = 255)
    @NotNull
    @Column(name = "name", nullable = false)
    private String name;

    @ColumnDefault("now()")
    @Column(name = "created_at")
    private OffsetDateTime created_at;

    // Использование AttributeConverter для корректного сопоставления Java ENUM
    // с нативным PostgreSQL ENUM 'permission_type'.
    @Convert(converter = PermissionTypeConverter.class)
    @Column(name = "permission_type", nullable = false)
    private PermissionType permission_type;

    public Group() {
    }


    public Group(String name, PermissionType permission_type) {
        this.permission_type(PermissionType.READ);
        this.name(String.format("%s_%s", name, permission_type.name().toLowerCase()));
    }
}