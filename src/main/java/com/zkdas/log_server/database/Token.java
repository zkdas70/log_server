package com.zkdas.log_server.database;

import javax.sql.DataSource;
import java.sql.*;
import java.time.LocalDateTime;

public class Token extends Entity{
    private int _id;
    private int _user_id;
    private String _token;
    private Date _date;
    private String _series;

    public Token(ResultSet rs) throws SQLException {
        super(rs);
        this._id = rs.getInt("id");
        this._user_id = rs.getInt("user_id");
        this._token = rs.getString("token");
        this._series = rs.getString("series");
        this._date = rs.getDate("last_used_date");
    }

    public Token() {
        super();
    }

    public void update(DataSource data_source) throws SQLException {
        String sql = "UPDATE tokens SET user_id = ?, token = ?, series = ?, last_used_date = ? WHERE id = ?";

        try (Connection conn = data_source.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            _set_attrs(ps);
            ps.setInt(5, this.get_id());
            ps.executeUpdate();
        }
    }

    public int insert(DataSource data_source) throws SQLException {
        String sql = "INSERT INTO tokens (user_id, token, series, last_used_date) " +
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
        ps.setString(3, this.get_series());
        ps.setDate(4, this.get_date());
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

    public String get_series(){
        return  this._series;
    }

    public void set_series(String series){
        this._series = series ;
    }

    public void set_date(Date date) {
        this._date = date;
    }

    public Date get_date() {
        return this._date;
    }
}
