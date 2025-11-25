create table groups
(
    id         serial
        primary key,
    name       varchar(255)                           not null
        constraint name_length_check
            check (length((name)::text) >= 4),
    created_at timestamp with time zone default now() not null
);

alter table groups
    owner to postgres;

