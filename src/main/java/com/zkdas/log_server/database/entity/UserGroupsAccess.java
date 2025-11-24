package com.zkdas.log_server.database.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Immutable;

import java.time.OffsetDateTime;

/**
 * Mapping for DB view
 */
@Getter
@Entity
@Immutable
@Table(name = "user_groups_access")
public class UserGroupsAccess {
    @Id
    @Column(name = "user_id")
    private Integer user_id;

    @Size(max = 100)
    @Column(name = "user_nickname", length = 100)
    private String user_nickname;

    @Column(name = "group_id")
    private Integer group_id;

    @Size(max = 255)
    @Column(name = "group_name")
    private String group_name;

    @Column(name = "permission_type")
    private Object permission_type;

    @Column(name = "added_at")
    private OffsetDateTime added_at;

}