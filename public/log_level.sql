create type log_level as enum ('DEBUG', 'INFO', 'WARN', 'ERROR', 'CRITICAL', 'TRACE');

alter type log_level owner to postgres;

create cast
    (varchar as log_level)
    with inout
    as implicit;

-- auto-generated definition
create type permission_type as enum ('read', 'write', 'admin');

alter type permission_type owner to postgres;

create cast
    (varchar as permission_type)
    with inout
    as implicit;
