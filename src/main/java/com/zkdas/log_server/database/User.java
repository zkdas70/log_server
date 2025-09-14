package com.zkdas.log_server.database;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;
import java.util.List;

enum UserRoles {
    USER,
    ADMIN,
    GUEST
}

public class User implements UserDetails {
    private int _id;
    private String _nick;
    private String _first_name;
    private String _last_name;
    private String _patronymic;
    private String _password_hash;
    private String _salt;


    public User(ResultSet rs) throws SQLException {
        this._id = rs.getInt("id");
        this._nick = rs.getString("nickname");
        this._first_name = rs.getString("first_name");
        this._last_name = rs.getString("last_name");
        this._patronymic = rs.getString("patronymic");
        this._password_hash = rs.getString("password_hash");
        this._salt = rs.getString("salt");
    }

    public User() {

    }

    public void update(DataSource data_source) throws SQLException {
        String sql = "UPDATE users SET nickname = ?, first_name = ?, last_name = ?, patronymic = ?, " +
                "password_hash = ?, salt = ? WHERE id = ?";

        try (Connection conn = data_source.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            _set_attrs(ps);

            ps.setInt(7, this.get_id());

        }
    }

    public int insert(DataSource data_source) throws SQLException {
        String sql = "INSERT INTO users (nickname, first_name, last_name, patronymic, password_hash, salt) " +
                "VALUES (?, ?, ?, ?, ?, ?) RETURNING id";

        try (Connection conn = data_source.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            _set_attrs(ps);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
        }
        throw new SQLException("Не удалось вставить пользователя");
    }

    public static void delete_by_id(DataSource data_source, int id) throws SQLException {
        String sql = "DELETE FROM users WHERE id = ?";

        try (Connection conn = data_source.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }


    private void _set_attrs(PreparedStatement ps) throws SQLException {
        ps.setString(1, this.get_nick());
        ps.setString(2, this.get_first_name());
        ps.setString(3, this.get_last_name());
        ps.setString(4, this.get_patronymic());
        ps.setString(5, this.get_password_hash());
        ps.setString(6, this.get_salt());
    }


    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of();
    }

    @Override
    public String getPassword() {
        return this._password_hash;
    }

    @Override
    public String getUsername() {
        return this._nick;
    }

    public int get_id() {
        return _id;
    }

    public String get_last_name() {
        return _last_name;
    }

    public void set_last_name(String lastName) {
        this._last_name = lastName;
    }

    public String get_nick() {
        return _nick;
    }

    public void set_nick(String nick) {
        this._nick = nick;

    }

    public String get_password_hash() {
        return _password_hash;
    }

    public void set_password_hash(String passwordHash) {
        this._password_hash = passwordHash;

    }

    public String get_patronymic() {
        return _patronymic;
    }

    public void set_patronymic(String patronymic) {
        this._patronymic = patronymic;

    }

    public String get_salt() {
        return _salt;
    }

    public void set_salt(String salt) {
        this._salt = salt;

    }

    public String get_first_name() {
        return _first_name;
    }

    public void set_first_name(String firstName) {
        this._first_name = firstName;
    }
}
