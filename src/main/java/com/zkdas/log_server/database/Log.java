package com.zkdas.log_server.database;

import javax.sql.DataSource;
import java.sql.*;

public class Log {
    private long _id;
    private Timestamp _timestamp;
    private String _logger_name;
    private String _level;
    private String _message;
    private String _json_params;
    private String _traceback;
    private String _filename;
    private Integer _line_number;
    private String _method_name;

    public Log(ResultSet rs) throws SQLException {
        this._id = rs.getLong("id");
        this._timestamp = rs.getTimestamp("timestamp");
        this._logger_name = rs.getString("logger_name");
        this._level = rs.getString("level");
        this._message = rs.getString("message");
        this._json_params = rs.getString("json_params");
        this._traceback = rs.getString("traceback");
        this._filename = rs.getString("filename");
        this._line_number = (Integer) rs.getObject("line_number");
        this._method_name = rs.getString("method_name");
    }

    public Log() {
    }

    public long insert(DataSource ds) throws SQLException {
        String sql = "INSERT INTO logs (timestamp, logger_name, level, message, json_params, traceback, filename, line_number, method_name) " +
                "VALUES (?, ?, ?, ?, ?::jsonb, ?, ?, ?, ?) RETURNING id";

        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            _set_attrs(ps);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    this._id = rs.getLong("id");
                    return this._id;
                }
            }
        }
        throw new SQLException("Не удалось вставить лог");
    }

    public void update(DataSource ds) throws SQLException {
        String sql = "UPDATE logs SET timestamp = ?, logger_name = ?, level = ?, message = ?, json_params = ?::jsonb, " +
                "traceback = ?, filename = ?, line_number = ?, method_name = ? WHERE id = ?";
        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            _set_attrs(ps);
            ps.setLong(10, this._id);

            ps.executeUpdate();
        }
    }

    public static void delete_by_id(DataSource ds, long id) throws SQLException {
        String sql = "DELETE FROM logs WHERE id = ?";
        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    private void _set_attrs(PreparedStatement ps) throws SQLException {
        ps.setTimestamp(1, this._timestamp);
        ps.setString(2, this._logger_name);
        ps.setString(3, this._level);
        ps.setString(4, this._message);
        ps.setString(5, this._json_params);
        ps.setString(6, this._traceback);
        ps.setString(7, this._filename);
        if (this._line_number != null) {
            ps.setInt(8, this._line_number);
        } else {
            ps.setNull(8, Types.INTEGER);
        }
        ps.setString(9, this._method_name);
    }

    // --- getters / setters ---
    public long get_id() {
        return _id;
    }

    public Timestamp get_timestamp() {
        return _timestamp;
    }

    public void set_timestamp(Timestamp timestamp) {
        this._timestamp = timestamp;
    }

    public String get_logger_name() {
        return _logger_name;
    }

    public void set_logger_name(String logger_name) {
        this._logger_name = logger_name;
    }

    public String get_level() {
        return _level;
    }

    public void set_level(String level) {
        this._level = level;
    }

    public String get_message() {
        return _message;
    }

    public void set_message(String message) {
        this._message = message;
    }

    public String get_json_params() {
        return _json_params;
    }

    public void set_json_params(String json_params) {
        this._json_params = json_params;
    }

    public String get_traceback() {
        return _traceback;
    }

    public void set_traceback(String traceback) {
        this._traceback = traceback;
    }

    public String get_filename() {
        return _filename;
    }

    public void set_filename(String filename) {
        this._filename = filename;
    }

    public Integer get_line_number() {
        return _line_number;
    }

    public void set_line_number(Integer line_number) {
        this._line_number = line_number;
    }

    public String get_method_name() {
        return _method_name;
    }

    public void set_method_name(String method_name) {
        this._method_name = method_name;
    }
}
