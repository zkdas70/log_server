-- auto-generated definition
create table logs
(
    id          bigserial
        primary key,
    timestamp   timestamp with time zone not null,
    logger_name text                     not null,
    level       log_level                not null,
    message     text                     not null,
    json_params jsonb,
    traceback   text,
    filename    text,
    line_number integer not null
        constraint line_number_check
            check (line_number >= 0),
    method_name text,
    program_id  integer
        constraint fk_program
            references programs
            on delete cascade
);

alter table logs
    owner to postgres;

