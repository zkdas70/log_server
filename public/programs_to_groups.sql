create table programs_to_groups
(
    program_id integer not null
        constraint fk_program
            references programs
            on delete cascade,
    group_id   integer not null
        constraint fk_permission
            references groups
            on delete cascade,
    primary key (program_id, group_id)
);

alter table programs_to_groups
    owner to postgres;

