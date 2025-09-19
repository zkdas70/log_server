package com.zkdas.log_server.database;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class GroupsToPermissions {
    private int _permission_id;
    private int _group_id;

    public GroupsToPermissions(ResultSet rs) throws SQLException {
        this._permission_id = rs.getInt("permission_id");
        this._group_id = rs.getInt("group_id");
    }

    public GroupsToPermissions() {
    }

    public void insert(DataSource ds) throws SQLException {
        String sql = "INSERT INTO groups_to_permissions (permission_id, group_id) VALUES (?, ?)";

        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, this._permission_id);
            ps.setInt(2, this._group_id);
            ps.executeUpdate();
        }
    }

    public static void delete(DataSource ds, int permission_id, int group_id) throws SQLException {
        String sql = "DELETE FROM groups_to_permissions WHERE permission_id = ? AND group_id = ?";
        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, permission_id);
            ps.setInt(2, group_id);
            ps.executeUpdate();
        }
    }

    // --- getters / setters ---
    public int get_permission_id() {
        return _permission_id;
    }

    public void set_permission_id(int permission_id) {
        this._permission_id = permission_id;
    }

    public int get_group_id() {
        return _group_id;
    }

    public void set_group_id(int group_id) {
        this._group_id = group_id;
    }
}
