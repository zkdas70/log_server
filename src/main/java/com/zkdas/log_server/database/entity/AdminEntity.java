package com.zkdas.log_server.database.entity;

import com.zkdas.log_server.database.entity.user.UserEntity;
import jakarta.persistence.*;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.OffsetDateTime;

@Getter
@Setter
@Entity
@Table(name = "admins")
public class AdminEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @NotNull
    @ColumnDefault("false")
    @Column(name = "is_root", nullable = false)
    private Boolean is_root = false;

    @NotNull
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;


    @NotNull
    @Column(name = "user_id", nullable = false, insertable = false, updatable = false)
    private Long user_id;

    @ColumnDefault("CURRENT_TIMESTAMP")
    @Column(name = "assigned_date")
    private OffsetDateTime assigned_date;

}