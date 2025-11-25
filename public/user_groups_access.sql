create view user_groups_access (user_id, user_nickname, group_id, group_name, permission_type, added_at) as
SELECT u.id       AS user_id,
       u.nickname AS user_nickname,
       g.id       AS group_id,
       g.name     AS group_name,
       utg.permission_type,
       utg.added_at
FROM users_to_groups utg
         JOIN users u ON u.id = utg.user_id
         JOIN groups g ON g.id = utg.group_id;

alter table user_groups_access
    owner to postgres;

