create table users_to_groups
(
    user_id         integer                                                  not null
        constraint fk_user
            references users
            on delete cascade,
    group_id        integer                                                  not null
        constraint fk_group
            references groups
            on delete cascade,
    added_at        timestamp with time zone default now(),
    permission_type permission_type          default 'read'::permission_type not null,
    primary key (user_id, group_id)
);

alter table users_to_groups
    owner to postgres;

grant delete, insert, select, update on fk_group to ???;

grant delete, insert, references, select, trigger, truncate, update on fk_group to postgres;

