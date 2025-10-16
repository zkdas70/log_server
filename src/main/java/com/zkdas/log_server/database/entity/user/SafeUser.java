package com.zkdas.log_server.database.entity.user;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "users")
public class SafeUser {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Size(max = 100)
    @NotNull
    @Column(name = "nickname", nullable = false, length = 100)
    private String nickname;

    @Size(max = 100)
    @Column(name = "first_name", length = 100)
    private String first_name;

    @Size(max = 100)
    @Column(name = "last_name", length = 100)
    private String last_name;

    @Size(max = 100)
    @Column(name = "patronymic", length = 100)
    private String patronymic;
}