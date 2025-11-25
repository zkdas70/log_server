create table programs
(
    id             serial
        primary key,
    name           varchar(255) not null
        constraint name_length_check
            check (length((name)::text) >= 5),
    responsible_id integer
        constraint fk_responsible
            references users
            on delete set null,
    author_id      integer      not null
        constraint fk_author
            references users
            on delete restrict,
    hash_token     text         not null
);

alter table programs
    owner to postgres;

