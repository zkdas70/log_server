package com.zkdas.log_server.database;

import javax.sql.DataSource;
import java.sql.*;

public class Token {
    private int _id;
    private int _user_id;
    private String _token;

    public Token(ResultSet rs) throws SQLException {
        this._id = rs.getInt("id");
        this._user_id = rs.getInt("user_id");
        this._token = rs.getString("token");
    }

    public Token() {
    }

    public void update(DataSource data_source) throws SQLException {
        String sql = "UPDATE tokens SET user_id = ?, token = ? WHERE id = ?";

        try (Connection conn = data_source.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            _set_attrs(ps);
            ps.setInt(5, this.get_id());
            ps.executeUpdate();
        }
    }

    public int insert(DataSource data_source) throws SQLException {
        String sql = "INSERT INTO tokens (user_id, token) " +
                "VALUES (?, ?) RETURNING id";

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
}
