package com.zkdas.log_server.database;

import javax.sql.DataSource;
import java.sql.*;

public class Group {
    private int _id;
    private String _name;
    private Timestamp _created_at;

    public Group(ResultSet rs) throws SQLException {
        this._id = rs.getInt("id");
        this._name = rs.getString("name");
        this._created_at = rs.getTimestamp("created_at");
    }

    public Group() {
    }

    public int insert(DataSource ds) throws SQLException {
        String sql = "INSERT INTO groups (name) VALUES (?) RETURNING id, created_at";

        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, this._name);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    this._id = rs.getInt("id");
                    this._created_at = rs.getTimestamp("created_at");
                    return this._id;
                }
            }
        }
        throw new SQLException("Не удалось вставить группу");
    }

    public void update(DataSource ds) throws SQLException {
        String sql = "UPDATE groups SET name = ? WHERE id = ?";
        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, this._name);
            ps.setInt(2, this._id);
            ps.executeUpdate();
        }
    }

    public static void delete_by_id(DataSource ds, int id) throws SQLException {
        String sql = "DELETE FROM groups WHERE id = ?";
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
}
