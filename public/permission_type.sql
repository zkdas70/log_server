create type permission_type as enum ('read', 'write', 'admin');

alter type permission_type owner to postgres;

