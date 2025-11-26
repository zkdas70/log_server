create table avatars
(
    user_id integer primary key unique not null
        constraint fk_user
            references users
            on delete cascade,
    path   text                not null
);

