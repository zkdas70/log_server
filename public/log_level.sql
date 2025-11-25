create type log_level as enum ('DEBUG', 'INFO', 'WARN', 'ERROR', 'CRITICAL', 'TRACE');

alter type log_level owner to postgres;

