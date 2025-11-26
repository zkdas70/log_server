package com.zkdas.log_server.database.entity;

import java.time.Instant;

public record UserGroupAccessDto(
        Integer user_id,
        String user_nickname,
        Integer group_id,
        String group_name,
        Object permission_type,
        Instant added_at
) {}
