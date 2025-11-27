package com.zkdas.log_server.database.entity;


public record ProgramsViewDto(Integer id, String program_name,
                              String author_nickname, String author_full_name, Integer author_id,
                              String responsible_nickname, String responsible_full_name, Integer responsible_id) {
}