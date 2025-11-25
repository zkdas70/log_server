create table tokens
(
    user_id        integer                                not null
        constraint fk_user
            references users
            on delete cascade,
    token          text                                   not null,
    last_used_date timestamp with time zone default now() not null,
    series         text                                   not null
);

alter table tokens
    owner to postgres;

create index tokens_user_id_index
    on tokens (user_id);

create index tokens_series_index
    on tokens (series);

