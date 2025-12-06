package com.zkdas.log_server.database.entity.user;

import lombok.NonNull;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;



public class CustomUserDetails implements UserDetails {
    private volatile UserEntity _user_entity;

    private final List<GrantedAuthority> _roles = new ArrayList<>();

    private final AdminLevel _admin_level;

    public CustomUserDetails(UserEntity user_entity, AdminLevel admin_level) {
        this._user_entity = user_entity;
        this._admin_level = admin_level;

        if (this._admin_level != AdminLevel.NOT_ADMIN) {
            this._roles.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
        }
    }

    public CustomUserDetails(UserEntity user_entity) {
        this(user_entity, AdminLevel.NOT_ADMIN);
    }

    public boolean is_admin() {
        return this._admin_level != AdminLevel.NOT_ADMIN;
    }

    public boolean is_root() {
        return this._admin_level == AdminLevel.ROOT;
    }

    public void add_role(@NonNull String role) {
        this._roles.add(new SimpleGrantedAuthority(String.format("ROLE_%s", role)));
    }

    public UserEntity user_entity() {
        return this._user_entity;
    }

    public void update_entity(UserEntity user_entity) {
        this._user_entity = user_entity;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return this._roles;
    }

    @Override
    public String getPassword() {
        return this._user_entity.password_hash();
    }

    @Override
    public String getUsername() {
        return this._user_entity.nickname();
    }
}
