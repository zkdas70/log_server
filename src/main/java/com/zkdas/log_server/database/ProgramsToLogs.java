package com.zkdas.log_server.database;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ProgramsToLogs {
    private int _program_id;
    private int _log_id;

    public ProgramsToLogs(ResultSet rs) throws SQLException {
        this._program_id = rs.getInt("program_id");
        this._log_id = rs.getInt("log_id");
    }

    public ProgramsToLogs() {
    }

    public void insert(DataSource ds) throws SQLException {
        String sql = "INSERT INTO program_logs (program_id, log_id) VALUES (?, ?)";

        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, this._program_id);
            ps.setInt(2, this._log_id);
            ps.executeUpdate();
        }
    }

    public static void delete(DataSource ds, int program_id, int log_id) throws SQLException {
        String sql = "DELETE FROM program_logs WHERE program_id = ? AND log_id = ?";
        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, program_id);
            ps.setInt(2, log_id);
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

    public int get_log_id() {
        return _log_id;
    }

    public void set_log_id(int permission_id) {
        this._log_id = permission_id;
    }
}
