create table admins
(
    is_root       boolean                  default false not null,
    user_id       integer                                not null
        unique
        constraint fk_user
            references users
            on delete cascade,
    id            serial
        primary key,
    assigned_date timestamp with time zone default CURRENT_TIMESTAMP
);

alter table admins
    owner to postgres;

