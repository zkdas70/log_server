package com.zkdas.log_server.repository;

import com.zaxxer.hikari.HikariDataSource;
import com.zkdas.log_server.database.Token;
import com.zkdas.log_server.database.User;
import org.springframework.security.web.authentication.rememberme.PersistentRememberMeToken;
import org.springframework.security.web.authentication.rememberme.PersistentTokenRepository;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.ZoneId;
import java.util.Date;
import java.util.Optional;

/**
 * Реализация {@link PersistentTokenRepository} для хранения
 * "remember-me" токенов в базе данных через JPA.
 *
 * <p>Используется Spring Security для того, чтобы автоматически
 * аутентифицировать пользователя при повторном входе, если у него
 * сохранена кука "remember-me".</p>
 *
 * <p>Каждая запись токена содержит:
 * <ul>
 *   <li>username – имя пользователя</li>
 *   <li>series – уникальный идентификатор серии токенов (ключ)</li>
 *   <li>token – текущее значение токена</li>
 *   <li>lastUsed – время последнего использования</li>
 * </ul>
 * </p>
 *
 * <p>Spring Security сам вызывает методы этого класса:
 * <ul>
 *   <li>{@link #createNewToken(PersistentRememberMeToken)} – при создании нового remember-me токена</li>
 *   <li>{@link #updateToken(String, String, Date)} – при обновлении существующего токена</li>
 *   <li>{@link #getTokenForSeries(String)} – при проверке токена из куки</li>
 *   <li>{@link #removeUserTokens(String)} – при logout или при очистке токенов пользователя</li>
 * </ul>
 * </p>
 */
@Repository
public class TokenRepository implements PersistentTokenRepository {
    private final DataSource _data_source;

    public TokenRepository(DataSource data_source) {
        this._data_source = data_source;
    }

    /**
     * Создает новую запись remember-me токена в БД.
     *
     * @param token объект {@link PersistentRememberMeToken}, содержащий данные о пользователе и токене
     */
    @Override
    public void createNewToken(PersistentRememberMeToken token) {
        String sql = "INSERT INTO tokens (user_id, token, series, last_used_date)" +
                "SELECT id, ?, ?, ? FROM users WHERE nickname = ?";

        try (Connection conn = _data_source.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(4, token.getUsername());

            ps.setString(1, token.getTokenValue());
            ps.setString(2, token.getSeries());
            ps.setDate(3, new java.sql.Date(token.getDate().getTime()));

            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Обновляет существующий remember-me токен в БД (новое значение токена и дата последнего использования).
     *
     * @param series     идентификатор серии токена
     * @param tokenValue новое значение токена
     * @param lastUsed   дата последнего использования
     */
    @Override
    public void updateToken(String series, String tokenValue, Date lastUsed) {
        String sql = "UPDATE tokens SET token=?, last_used_date=? WHERE series =?";

        try (Connection conn = _data_source.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(3, series);
            ps.setString(1, tokenValue);
            ps.setDate(2, new java.sql.Date(lastUsed.getTime()));

            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Загружает токен по идентификатору серии.
     *
     * @param seriesId идентификатор серии токена
     * @return {@link PersistentRememberMeToken} если найден, иначе {@code null}
     */
    @Override
    public PersistentRememberMeToken getTokenForSeries(String seriesId) {
        String sql = "SELECT token, series, last_used_date, username FROM tokens_with_username WHERE series = ?";

        try (Connection conn = _data_source.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, seriesId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new PersistentRememberMeToken(
                            rs.getString("username"),
                            rs.getString("series"),
                            rs.getString("token"),
                            rs.getDate("last_used_date")
                    );
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return null;
    }

    /**
     * Удаляет все remember-me токены пользователя.
     *
     * <p>Вызывается при logout или при ручном сбросе токенов.</p>
     *
     * @param username имя пользователя
     */
    @Override
    public void removeUserTokens(String username) {
        String sql = "DELETE FROM tokens WHERE tokens.user_id IN (SELECT id FROM users WHERE nickname = ?)";

        try (Connection conn = _data_source.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
