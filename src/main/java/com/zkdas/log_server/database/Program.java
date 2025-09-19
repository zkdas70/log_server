package com.zkdas.log_server.database;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Program {
    private int _id;
    private String _name;
    private int _responsible_id;
    private int _author_id;
    private String _hash_token;
    private String _salt;

    public Program(ResultSet rs) throws SQLException {
        this._id = rs.getInt("id");
        this._name = rs.getString("name");
        this._responsible_id = rs.getInt("responsible_id");
        this._author_id = rs.getInt("author_id");
        this._hash_token = rs.getString("hash_token");
        this._salt = rs.getString("salt");
    }

    public Program() {
    }

    public int insert(DataSource ds) throws SQLException {
        String sql = "INSERT INTO programs (name, responsible_id, author_id, hash_token, salt) " +
                "VALUES (?, ?, ?, ?, ?) RETURNING id";

        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            _set_attrs(ps);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    this._id = rs.getInt("id");
                    return this._id;
                }
            }
        }
        throw new SQLException("Не удалось вставить программу");
    }

    public void update(DataSource ds) throws SQLException {
        String sql = "UPDATE programs SET name = ?, responsible_id = ?, author_id = ?, hash_token = ?, salt = ? WHERE id = ?";
        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            _set_attrs(ps);
            ps.setInt(6, this._id);
            ps.executeUpdate();
        }
    }

    public static void delete_by_id(DataSource ds, int id) throws SQLException {
        String sql = "DELETE FROM programs WHERE id = ?";
        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private void _set_attrs(PreparedStatement ps) throws SQLException {
        ps.setString(1, this._name);
        ps.setInt(2, this._responsible_id);
        ps.setInt(3, this._author_id);
        ps.setString(4, this._hash_token);
        ps.setString(5, this._salt);
    }

    // --- getters / setters ---
    public int get_id() {
        return _id;
    }

    public void set_id(int id) {
        this._id = id;
    }

    public String get_name() {
        return _name;
    }

    public void set_name(String name) {
        this._name = name;
    }

    public int get_responsible_id() {
        return _responsible_id;
    }

    public void set_responsible_id(int responsible_id) {
        this._responsible_id = responsible_id;
    }

    public int get_author_id() {
        return _author_id;
    }

    public void set_author_id(int author_id) {
        this._author_id = author_id;
    }

    public String get_hash_token() {
        return _hash_token;
    }

    public void set_hash_token(String hash_token) {
        this._hash_token = hash_token;
    }

    public String get_salt() {
        return _salt;
    }

    public void set_salt(String salt) {
        this._salt = salt;
    }
}
