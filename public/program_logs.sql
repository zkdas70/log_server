create table program_logs
(
    program_id integer not null
        constraint fk_program
            references programs
            on delete cascade,
    log_id     bigint  not null
        constraint fk_log
            references logs
            on delete cascade,
    primary key (program_id, log_id)
);

alter table program_logs
    owner to postgres;

