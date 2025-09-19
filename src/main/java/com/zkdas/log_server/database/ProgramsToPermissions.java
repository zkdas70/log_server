package com.zkdas.log_server.database;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ProgramsToPermissions {
    private int _program_id;
    private int _permission_id;

    public ProgramsToPermissions(ResultSet rs) throws SQLException {
        this._program_id = rs.getInt("program_id");
        this._permission_id = rs.getInt("permission_id");
    }

    public ProgramsToPermissions() {
    }

    public void insert(DataSource ds) throws SQLException {
        String sql = "INSERT INTO programs_to_permissions (program_id, permission_id) VALUES (?, ?)";

        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, this._program_id);
            ps.setInt(2, this._permission_id);
            ps.executeUpdate();
        }
    }

    public static void delete(DataSource ds, int program_id, int permission_id) throws SQLException {
        String sql = "DELETE FROM programs_to_permissions WHERE program_id = ? AND permission_id = ?";
        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, program_id);
            ps.setInt(2, permission_id);
            ps.executeUpdate();
        }
    }

    // --- getters / setters ---
    public int get_program_id() {
        return _program_id;
    }

    public void set_program_id(int program_id) {
        this._program_id = program_id;
    }

    public int get_permission_id() {
        return _permission_id;
    }

    public void set_permission_id(int permission_id) {
        this._permission_id = permission_id;
    }
}
