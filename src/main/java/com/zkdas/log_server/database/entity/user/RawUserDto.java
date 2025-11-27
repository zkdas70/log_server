package com.zkdas.log_server.database.entity.user;

public record RawUserDto(String nickname, String raw_password,
                         String first_name, String last_name, String patronymic) {
}
