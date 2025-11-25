create view tokens_with_user(user_id, username, token, last_used_date, series) as
SELECT tokens.user_id,
       users.nickname AS username,
       tokens.token,
       tokens.last_used_date,
       tokens.series
FROM tokens
         JOIN users ON users.id = tokens.user_id;

alter table tokens_with_user
    owner to postgres;

