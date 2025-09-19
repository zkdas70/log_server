package com.zkdas.log_server.database;

import javax.sql.DataSource;
import java.sql.*;

public class UsersToGroups {
    private int _user_id;
    private int _group_id;
    private Timestamp _added_at;

    public UsersToGroups(ResultSet rs) throws SQLException {
        this._user_id = rs.getInt("user_id");
        this._group_id = rs.getInt("group_id");
        this._added_at = rs.getTimestamp("added_at");
    }

    public UsersToGroups() {
    }

    public void insert(DataSource ds) throws SQLException {
        String sql = "INSERT INTO users_to_groups (user_id, group_id) VALUES (?, ?) RETURNING added_at";

        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, this._user_id);
            ps.setInt(2, this._group_id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    this._added_at = rs.getTimestamp("added_at");
                }
            }
        }
    }

    public static void delete(DataSource ds, int user_id, int group_id) throws SQLException {
        String sql = "DELETE FROM users_to_groups WHERE user_id = ? AND group_id = ?";
        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, user_id);
            ps.setInt(2, group_id);
            ps.executeUpdate();
        }
    }

    // --- getters / setters ---
    public int get_user_id() {
        return _user_id;
    }

    public void set_user_id(int user_id) {
        this._user_id = user_id;
    }

    public int get_group_id() {
        return _group_id;
    }

    public void set_group_id(int group_id) {
        this._group_id = group_id;
    }

    public Timestamp get_added_at() {
        return _added_at;
    }
}
