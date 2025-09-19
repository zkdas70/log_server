package com.zkdas.log_server.database;

import javax.sql.DataSource;
import java.sql.*;

public class Permission {
    private int _id;
    private String _name;
    private Timestamp _created_at;
    private String _type; // храню как строку ENUM-а

    public Permission(ResultSet rs) throws SQLException {
        this._id = rs.getInt("id");
        this._name = rs.getString("name");
        this._created_at = rs.getTimestamp("created_at");
        this._type = rs.getString("type");
    }

    public Permission() {
    }

    public int insert(DataSource ds) throws SQLException {
        String sql = "INSERT INTO permissions (name, type) VALUES (?, ?) RETURNING id, created_at";

        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, this._name);
            ps.setString(2, this._type);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    this._id = rs.getInt("id");
                    this._created_at = rs.getTimestamp("created_at");
                    return this._id;
                }
            }
        }
        throw new SQLException("Не удалось вставить permission");
    }

    public void update(DataSource ds) throws SQLException {
        String sql = "UPDATE permissions SET name = ?, type = ? WHERE id = ?";
        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, this._name);
            ps.setString(2, this._type);
            ps.setInt(3, this._id);
            ps.executeUpdate();
        }
    }

    public static void delete_by_id(DataSource ds, int id) throws SQLException {
        String sql = "DELETE FROM permissions WHERE id = ?";
        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // --- getters / setters ---
    public int get_id() {
        return _id;
    }

    public String get_name() {
        return _name;
    }

    public void set_name(String name) {
        this._name = name;
    }

    public Timestamp get_created_at() {
        return _created_at;
    }

    public String get_type() {
        return _type;
    }

    public void set_type(String type) {
        this._type = type;
    }
}
