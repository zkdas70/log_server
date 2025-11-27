create table public.users
(
    id            serial
        primary key,
    nickname      varchar(100) not null
        unique
        constraint nickname_length_check
            check (length((nickname)::text) >= 3),
    first_name    varchar(100),
    last_name     varchar(100),
    patronymic    varchar(100),
    password_hash text         not null,
    avatar_path   text
);

alter table public.users
    owner to postgres;

