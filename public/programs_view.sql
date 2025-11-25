create view programs_view
            (id, program_name, author_nickname, author_full_name, author_id, responsible_nickname,
             responsible_full_name, responsible_id)
as
SELECT programs.id,
       programs.name                                                                               AS program_name,
       author.nickname                                                                             AS author_nickname,
       concat_ws(' '::text, author.last_name, author.first_name, author.patronymic)                AS author_full_name,
       programs.author_id,
       responsible.nickname                                                                        AS responsible_nickname,
       concat_ws(' '::text, responsible.last_name, responsible.first_name,
                 responsible.patronymic)                                                           AS responsible_full_name,
       programs.responsible_id
FROM programs
         LEFT JOIN users author ON programs.author_id = author.id
         LEFT JOIN users responsible ON programs.responsible_id = responsible.id;

alter table programs_view
    owner to postgres;

