package com.zkdas.log_server.database;

import jakarta.persistence.*;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Entity
@Table(name = "users")
public class User implements UserDetails {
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

    @NotNull
    @Column(name = "password_hash", nullable = false, length = Integer.MAX_VALUE)
    private String password_hash;

    public Long get_id() {
        return this.id;
    }

    public void set_id(Long id) {
        this.id = id;
    }

    public String get_nickname() {
        return this.nickname;
    }

    public void set_nickname(String nickname) {
        this.nickname = nickname;
    }

    public String get_first_name() {
        return this.first_name;
    }

    public void set_first_name(String first_name) {
        this.first_name = first_name;
    }

    public String get_last_name() {
        return this.last_name;
    }

    public void set_last_name(String last_name) {
        this.last_name = last_name;
    }

    public String get_patronymic() {
        return this.patronymic;
    }

    public void set_patronymic(String patronymic) {
        this.patronymic = patronymic;
    }

    public String get_password_hash() {
        return this.password_hash;
    }

    public void set_password_hash(String password_hash) {
        this.password_hash = password_hash;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of();
    }

    @Override
    public String getPassword() {
        return this.password_hash;
    }

    @Override
    public String getUsername() {
        return this.nickname;
    }
}