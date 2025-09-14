package com.zkdas.log_server.database;

import javax.sql.DataSource;
import java.sql.*;

public class Token {
    private int _id;
    private int _user_id;
    private String _token;
    private String _refresh_token;
    private boolean _is_revoked;

    public Token(ResultSet rs) throws SQLException {
        this._id = rs.getInt("id");
        this._user_id = rs.getInt("user_id");
        this._token = rs.getString("token");
        this._refresh_token = rs.getString("refresh_token");
        this._is_revoked = rs.getBoolean("is_revoked");
    }

    public Token() {
    }

    public void update(DataSource data_source) throws SQLException {
        String sql = "UPDATE tokens SET user_id = ?, token = ?, refresh_token = ?, is_revoked = ? WHERE id = ?";

        try (Connection conn = data_source.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            _set_attrs(ps);
            ps.setInt(5, this.get_id());
            ps.executeUpdate();
        }
    }

    public int insert(DataSource data_source) throws SQLException {
        String sql = "INSERT INTO tokens (user_id, token, refresh_token, is_revoked) " +
                "VALUES (?, ?, ?, ?) RETURNING id";

        try (Connection conn = data_source.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            _set_attrs(ps);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    this._id = rs.getInt("id");
                    return this._id;
                }
            }
        }
        throw new SQLException("Не удалось вставить токен");
    }

    public static void delete_by_id(DataSource data_source, int id) throws SQLException {
        String sql = "DELETE FROM tokens WHERE id = ?";

        try (Connection conn = data_source.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private void _set_attrs(PreparedStatement ps) throws SQLException {
        ps.setInt(1, this.get_user_id());
        ps.setString(2, this.get_token());
        ps.setString(3, this.get_refresh_token());
        ps.setBoolean(4, this.is_revoked());
    }

    // --- getters / setters ---

    public int get_id() {
        return _id;
    }

    public int get_user_id() {
        return _user_id;
    }

    public void set_user_id(int user_id) {
        this._user_id = user_id;
    }

    public String get_token() {
        return _token;
    }

    public void set_token(String token) {
        this._token = token;
    }

    public String get_refresh_token() {
        return _refresh_token;
    }

    public void set_refresh_token(String refresh_token) {
        this._refresh_token = refresh_token;
    }

    public boolean is_revoked() {
        return _is_revoked;
    }

    public void set_revoked(boolean revoked) {
        this._is_revoked = revoked;
    }
}
